#!/usr/bin/env bash
# End-to-end API smoke test against a running backend with demo data.
#   ./scripts/smoke-test.sh [base-url]   (default http://localhost:9100)
# Run against a FRESH demo database (it creates a dispute on parcel 105 the first time).
# Needs: curl, python3. Reads the DEV OTP from the backend log file given in $CS_LOG (optional).
set -euo pipefail
U=${1:-http://localhost:9100}
H='content-type: application/json'
PASS=0; FAIL=0
KHARIF=d0000000-0000-4000-8000-000000000010
VILLAGE=d0000000-0000-4000-8000-000000000003
P4=f0000000-0000-4000-8000-000000000004
P5=f0000000-0000-4000-8000-000000000005
P20=f0000000-0000-4000-8000-000000000020

j() { python3 -c "import sys,json; d=json.load(sys.stdin); print(eval(sys.argv[1]))" "$1"; }
call() { # token path body -> prints "code|body"
  local tok=$1 path=$2 body=$3
  curl -s -w '\n%{http_code}' "$U/$path" -H "$H" ${tok:+-H "X-AUTH-TOKEN: $tok"} -d "$body"
}
expect() { # name expected-code token path body [python-check]
  local name=$1 code=$2 out body status
  out=$(call "$3" "$4" "$5"); status=${out##*$'\n'}; body=${out%$'\n'*}
  if [[ "$status" == "$code" ]] && { [[ -z "${6:-}" ]] || [[ "$(echo "$body" | j "$6")" == "True" ]]; }; then
    PASS=$((PASS+1)); echo "  ok   $name"
  else
    FAIL=$((FAIL+1)); echo "  FAIL $name -> $status $(echo "$body" | cut -c1-200)"
  fi
  LAST="$body"
}
login() { call "" session/login "{\"payload\":{\"username\":\"$1\",\"password\":\"CropSakshi@2026\"}}" | head -1 | j "d['payload']['sessionToken']"; }

echo "== Auth"
MAO=$(login mao.demo); AEO=$(login aeo.demo); ADMIN=$(login admin); ML=$(login ml.operator)
expect "bad password rejected" 401 "" session/login '{"payload":{"username":"aeo.demo","password":"nope"}}'
expect "missing token rejected" 400 "" dashboard/summary "{\"payload\":{\"seasonId\":\"$KHARIF\"}}"

echo "== Dictionaries / geography"
expect "dictionaries bilingual" 200 "$MAO" dictionary/code '{"payload":{"codes":["CS_CROP","CS_TASK_STATUS"]}}' "any(e['displayNameTe']=='వరి' for e in d['payload']['CS_CROP'])"
expect "seasons" 200 "$MAO" season/list '{"payload":{}}' "len(d['payload'])==2"
expect "villages in scope" 200 "$AEO" geography/villages '{"payload":{}}' "len(d['payload'])==1"

echo "== Map + dashboard"
expect "parcel map geojson" 200 "$MAO" parcel/map "{\"payload\":{\"seasonId\":\"$KHARIF\",\"villageId\":\"$VILLAGE\"}}" "len(d['payload']['features'])==40"
expect "dashboard" 200 "$MAO" dashboard/summary "{\"payload\":{\"seasonId\":\"$KHARIF\"}}" "d['payload']['totalParcels']==40 and d['payload']['illustrativePredictions']>0"
expect "search by survey no" 200 "$MAO" parcel/search "{\"payload\":{\"seasonId\":\"$KHARIF\",\"surveyNumber\":\"113\"},\"limit\":10,\"offset\":0,\"filter\":{}}" "d['totalCount']==2"
echo "== Farmer (OTP)"
call "" session/otp/request '{"payload":{"phone":"+919000000002"}}' >/dev/null
sleep 1
if [[ -n "${CS_LOG:-}" ]]; then
  CODE=$(grep -o "phone=+919000000002 code=[0-9]*" "$CS_LOG" | tail -1 | grep -o '[0-9]*$')
  FARMER=$(call "" session/otp/verify "{\"payload\":{\"phone\":\"+919000000002\",\"code\":\"$CODE\"}}" | head -1 | j "d['payload']['sessionToken']")
  expect "farmer sees only linked parcels" 200 "$FARMER" parcel/mine "{\"payload\":{\"seasonId\":\"$KHARIF\"}}" "len(d['payload']['features'])==2"
  expect "farmer cannot use officer map" 403 "$FARMER" parcel/map "{\"payload\":{\"seasonId\":\"$KHARIF\",\"villageId\":\"$VILLAGE\"}}"
  expect "farmer blocked from other parcel" 403 "$FARMER" parcel/detail "{\"payload\":{\"parcelId\":\"$P20\",\"seasonId\":\"$KHARIF\"}}"
  KEY=bk-$RANDOM-$RANDOM
  BOOK="{\"payload\":{\"parcelId\":\"$P5\",\"seasonId\":\"$KHARIF\",\"sowingDate\":\"2026-07-05\",\"irrigationCode\":\"RAINFED\",\"items\":[{\"cropCode\":\"COTTON\",\"areaHa\":0.3,\"isIntercrop\":false}],\"notes\":null,\"idempotencyKey\":\"$KEY\",\"capturedAt\":null}}"
  expect "farmer books crop" 200 "$FARMER" booking/create "$BOOK" "d['payload']['items'][0]['cropCode']=='COTTON'"; B1=$(echo "$LAST" | j "d['payload']['id']")
  expect "booking retry is idempotent" 200 "$FARMER" booking/create "$BOOK" "d['payload']['id']=='$B1'"
  expect "area over parcel rejected" 422 "$FARMER" booking/create "{\"payload\":{\"parcelId\":\"$P5\",\"seasonId\":\"$KHARIF\",\"items\":[{\"cropCode\":\"COTTON\",\"areaHa\":50,\"isIntercrop\":false}],\"idempotencyKey\":\"x-$RANDOM\"}}"
  expect "farmer corrects prediction -> dispute" 200 "$FARMER" verification/farmer "{\"payload\":{\"parcelId\":\"$P5\",\"seasonId\":\"$KHARIF\",\"decisionCode\":\"CORRECTED\",\"cropCode\":\"COTTON\",\"idempotencyKey\":\"fv-$RANDOM-$RANDOM\"}}" "d['payload']['taskCreated'] is not None"
  expect "officer cannot farmer-verify" 403 "$AEO" verification/farmer "{\"payload\":{\"parcelId\":\"$P5\",\"seasonId\":\"$KHARIF\",\"decisionCode\":\"REPORTED\",\"cropCode\":\"COTTON\",\"idempotencyKey\":\"o-$RANDOM\"}}"
else
  echo "  (skip farmer OTP flow: set CS_LOG=<backend log> to read the DEV OTP)"
fi

echo "== Tasks + inspection"
expect "AEO sees own tasks" 200 "$AEO" task/list "{\"payload\":{\"seasonId\":\"$KHARIF\",\"mine\":true},\"limit\":50,\"offset\":0,\"filter\":{}}" "d['totalCount']>=2"
TASK=$(echo "$LAST" | j "[t['id'] for t in d['payload'] if t['parcelId']=='$P4'][0]")
LAT=$(echo "$LAST" | j "[t['centroidLat'] for t in d['payload'] if t['parcelId']=='$P4'][0]")
LON=$(echo "$LAST" | j "[t['centroidLon'] for t in d['payload'] if t['parcelId']=='$P4'][0]")
expect "inspection far from parcel rejected" 422 "$AEO" verification/inspect "{\"payload\":{\"taskId\":\"$TASK\",\"parcelId\":\"$P4\",\"seasonId\":\"$KHARIF\",\"cropCode\":\"COTTON\",\"lat\":17.40,\"lon\":78.48,\"gpsAccuracyM\":8,\"idempotencyKey\":\"in-$RANDOM\"}}"
expect "inspection on site" 200 "$AEO" verification/inspect "{\"payload\":{\"taskId\":\"$TASK\",\"parcelId\":\"$P4\",\"seasonId\":\"$KHARIF\",\"cropCode\":\"COTTON\",\"lat\":$LAT,\"lon\":$LON,\"gpsAccuracyM\":6,\"notes\":\"Cotton ~40 days\",\"idempotencyKey\":\"in-$RANDOM-$RANDOM\"}}"
expect "AEO cannot resolve" 403 "$AEO" task/resolve "{\"payload\":{\"taskId\":\"$TASK\",\"cropCode\":\"COTTON\",\"note\":\"x\"}}"
expect "MAO resolves dispute" 200 "$MAO" task/resolve "{\"payload\":{\"taskId\":\"$TASK\",\"cropCode\":\"COTTON\",\"note\":\"Field inspection confirms cotton\"}}"
expect "register shows resolution" 200 "$MAO" parcel/detail "{\"payload\":{\"parcelId\":\"$P4\",\"seasonId\":\"$KHARIF\"}}" "d['payload']['summary']['registerStatus']=='RESOLVED' and d['payload']['summary']['registerCropCode']=='COTTON' and d['payload']['summary']['predictedCropCode']=='REDGRAM'"

echo "== Stress + ML + admin"
expect "stress alerts" 200 "$MAO" stress/list "{\"payload\":{\"seasonId\":\"$KHARIF\"}}" "len(d['payload'])>=1"
expect "ML writes prediction" 200 "$ML" prediction/write "{\"payload\":[{\"parcelId\":\"$P20\",\"seasonId\":\"$KHARIF\",\"modelName\":\"cropsakshi-demo\",\"modelVersion\":\"0.0.1\",\"cropCode\":\"MAIZE\",\"confidence\":0.55,\"probabilities\":{\"MAIZE\":0.55,\"COTTON\":0.4},\"statusCode\":\"PREDICTED\",\"statusReason\":null,\"evidenceCutoff\":\"2026-10-01\",\"observationCount\":11,\"validPixelCount\":70,\"isIllustrative\":true}]}" "d['payload']['written']==1"
expect "invalid prediction rejected" 422 "$ML" prediction/write "{\"payload\":[{\"parcelId\":\"$P20\",\"seasonId\":\"$KHARIF\",\"modelName\":\"cropsakshi-demo\",\"modelVersion\":\"0.0.1\",\"cropCode\":\"MAIZE\",\"confidence\":0.5,\"statusCode\":\"INSUFFICIENT_DATA\",\"evidenceCutoff\":\"2026-10-01\",\"observationCount\":1,\"isIllustrative\":true}]}"
expect "officer cannot write predictions" 403 "$MAO" prediction/write '{"payload":[]}'
expect "MAO cannot create sys admin" 403 "$MAO" user/create "{\"payload\":{\"username\":\"x.y\",\"fullName\":\"X\",\"groupCode\":\"CS_SYS_ADMIN\",\"password\":\"Abcdefgh12\",\"scopeLevel\":\"STATE\"}}"
expect "admin audit log" 200 "$ADMIN" audit/list '{"payload":{},"limit":5,"offset":0}' "d['totalCount']>0"

echo; echo "passed=$PASS failed=$FAIL"; [[ $FAIL -eq 0 ]]
