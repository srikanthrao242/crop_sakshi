// Mirrors CropSakshiService com.cropsakshi.api.data.entity.* (Domain.scala, Session.scala, Admin.scala)

export interface SimpleResponse<A> { payload: A; message: string }
export interface PaginatedResponse<A> { payload: A[]; totalCount: number; hasNextPage: boolean }
export interface ApiError { message: string; code: string; field?: string | null }

export interface UserPermissionInfo {
    userRoleId: string; personId: string; username: string; fullName: string; fullNameTe?: string;
    groupCode: string; groupName: string; farmerId?: string; language: string; permissions: string[];
    sessionToken: string; refreshToken: string; sessionExpires: string; refreshExpires: string;
}

export interface DictionaryEntry {
    id: string; typeCode: string; code: string; displayName: string; displayNameTe?: string;
    description: string; sortOrder: number; active: boolean;
}
export interface DictionaryTypeDto { id: string; code: string; displayName?: string; displayNameTe?: string; tableName: string; systemGenerated: boolean }

export type GeoLevel = "district" | "mandal" | "village";
export interface GeoNode {
    id: string; level: GeoLevel; code?: string | null; name: string; nameTe?: string | null; areaHa?: number | null;
    hasBoundary: boolean; boundarySource?: "UPLOADED" | "DERIVED" | null;
    mandals?: number | null; villages?: number | null; villagesWithBoundary?: number | null; parcels?: number | null; createdAt: string; updatedAt?: string | null;
}
export interface ParcelNode {
    id: string; surveyNumber: string; subdivision: string; areaHa?: number | null; recordedAreaHa?: number | null; sourceCode: string;
    geometryStatus: string; insideVillage?: boolean | null; sourceReference?: string | null; updatedAt: string;
}
export interface GeoBrowseResult { parent?: GeoNode | null; children: GeoNode[]; parcels: ParcelNode[] }
export interface GeoSearchHit { level: GeoLevel; id: string; code?: string | null; name: string; nameTe?: string | null; path: string; districtId?: string | null; mandalId?: string | null }
export interface GeoFileImport {
    occurredAt: string; username?: string | null; fullName?: string | null; level: string; fileName: string; format: string;
    rowsRead: number; imported: number; skipped: number; withBoundary: number; outcome: string; problems: string[];
}
export interface GeoUnit { id: string; name: string; nameTe?: string; lgdCode?: string; parentId?: string; isDemo: boolean; parcels?: number }
export interface Season {
    id: string; seasonCode: string; seasonName: string; seasonNameTe?: string; agriYear: string;
    startDate: string; endDate: string; bookingOpen: boolean; active: boolean;
}

export type RegisterStatus = "RESOLVED" | "OFFICER_VERIFIED" | "FARMER_CONFIRMED" | "DISPUTED" | "AWAITING_FARMER" | "REPORTED_ONLY" | "NO_DATA";

export interface ParcelSummary {
    id: string; villageId: string; villageName: string; villageNameTe?: string | null; surveyNumber: string; subdivision: string; areaHa?: number;
    isDemo: boolean; farmerCropCode?: string; farmerCropCodes?: string; predictedCropCode?: string;
    predictedConfidence?: number; predictionStatusCode?: string; predictionIsIllustrative?: boolean;
    farmerVerifiedCropCode?: string; officerCropCode?: string; registerCropCode?: string;
    registerStatus: RegisterStatus; openTaskCount: number; centroidLat?: number; centroidLon?: number;
}
export interface ParcelFarmer { farmerId: string; name: string; nameTe?: string; phoneMasked?: string; linkSource: string; shareFraction?: number; tenureCode?: string }
export interface BookingItem { cropCode: string; areaHa: number; isIntercrop: boolean }
export interface Booking {
    id: string; parcelId: string; seasonId: string; reportedBy: string; reportedByName?: string; farmerId?: string; farmerName?: string; sowingDate?: string;
    irrigationCode?: string; notes?: string; superseded: boolean; items: BookingItem[]; createdAt: string;
}
export interface CreateBookingReq {
    parcelId: string; seasonId: string; sowingDate: string | null; irrigationCode: string | null; items: BookingItem[];
    notes: string | null; idempotencyKey: string; capturedAt: string | null; farmerId: string | null;
}
export interface Prediction {
    id: string; cropCode?: string; confidence?: number; probabilities?: Record<string, number>; statusCode: string;
    statusReason?: string; evidenceCutoff: string; observationCount: number; validPixelCount?: number;
    isIllustrative: boolean; modelName: string; modelVersion: string; modelIsExperimental: boolean; createdAt: string;
}
export interface Verification {
    id: string; sourceCode: string; decisionCode: string; cropCode: string; sownAreaHa?: number; verifiedBy: string;
    verifiedByName?: string; notes?: string; lat?: number; lon?: number; gpsAccuracyM?: number; capturedAt?: string;
    uploadedAt: string; taskId?: string;
}
export interface TaskDto {
    id: string; parcelId: string; seasonId: string; surveyNumber: string; subdivision: string; villageName: string; villageNameTe?: string | null;
    reasonCode: string; statusCode: string; priority: number; assignedTo?: string; assignedToName?: string; assignedToNameTe?: string; dueDate?: string;
    predictedCropCode?: string; farmerCropCode?: string; resolutionCropCode?: string; resolutionNote?: string;
    centroidLat?: number; centroidLon?: number; createdAt: string;
}
export interface StressAlert {
    id: string; parcelId: string; surveyNumber: string; subdivision: string; villageName: string; villageNameTe?: string | null; metric: string;
    observedValue?: number; expectedValue?: number; zScore?: number; comparisonBasis?: string; statusCode: string;
    taskId?: string; isIllustrative: boolean; createdAt: string;
}
export interface AreaStressAlert {
    id: string; villageId: string; villageName: string; mandalName: string; cropCode: string; observedOn: string;
    fieldsSeen: number; fieldsDropped: number; medianBefore?: number | null; medianNow?: number | null; comparisonBasis?: string | null;
    statusCode: string; note?: string | null; actionedBy?: string | null; actionedAt?: string | null;
}
export interface ParcelDetail {
    summary: ParcelSummary; sourceCode: string; geometryStatusCode: string; geojson?: GeoJSON.Geometry;
    farmers: ParcelFarmer[]; bookings: Booking[]; predictions: Prediction[]; verifications: Verification[];
    tasks: TaskDto[]; stressAlerts: StressAlert[];
}
export interface Assignee { id: string; name: string; nameTe?: string; openTasks: number }

export interface CountByCode { code: string; count: number }
export interface CropArea { cropCode: string; farmerReportedHa: number; predictedHa: number; registerHa: number }
export interface DashboardSummary {
    totalParcels: number; totalAreaHa: number; demoParcels: number; parcelsWithBooking: number; parcelsWithPrediction: number;
    predictionStatus: CountByCode[]; registerStatus: CountByCode[]; openTasks: number; newStressAlerts: number;
    cropAreas: CropArea[]; illustrativePredictions: number;
}

export interface ScopeDto { level: string; districtId?: string; mandalId?: string; villageId?: string; name?: string }
export interface UserSummary {
    id: string; username: string; fullName: string; fullNameTe?: string; phone?: string; email?: string;
    groupCode: string; groupName: string; active: boolean; language: string; lastLoginAt?: string; farmerId?: string;
    scopes: ScopeDto[];
}
export interface CreateUserReq {
    username?: string; fullName: string; fullNameTe?: string; phone?: string; email?: string; groupCode: string;
    password?: string; language?: string; scopeLevel: string; districtId?: string; mandalId?: string; villageId?: string; villageIds?: string[];
}
export interface PermissionGroup { id: string; code: string; displayName: string; displayNameTe?: string; description: string }
export interface PermissionInfo { id: string; code: string; displayName: string; description: string }
export interface AuditEntry {
    id: string; occurredAt: string; actorId?: string; actorUsername?: string; actorName?: string; action: string;
    entity: string; entityId?: string; detail?: unknown;
}
export interface ModelVersion { id: string; name: string; version: string; algorithm: string; cropClasses: string[]; isExperimental: boolean; trainingData?: string; createdAt: string; metrics?: ModelMetrics | null }
/** Per-cutoff validation of an early-season model set (CropSakshiML early.py); byDay keyed by day of the season. */
export interface EarlyDayMetrics { fields: number; accuracy: number; macroF1: number; recall: Record<string, number>; sureShare: number; sureAccuracy: number | null; oddOneOut?: { fields: number; accuracy: number } }
export interface ModelMetrics { validation?: string; macroF1?: number; byDay?: Record<string, EarlyDayMetrics>; byDayNewMandal?: Record<string, EarlyDayMetrics>; validationNewMandal?: string | null; sureThreshold?: number; [k: string]: unknown }

// ---------------------------------------------------------------- Satellite evidence / ML jobs
export interface FeaturePoint {
    parcelId: string; observationId: string; sceneId: string; acquiredAt: string; sourceCode: string;
    validPixels: number; interiorPixels?: number; cloudFraction?: number; ndviMedian?: number; ndviMean?: number;
    ndwiMean?: number; eviMean?: number; extra?: { lswiMean?: number; waterFraction?: number }; qualityOk: boolean;
    vvMeanDb?: number; vhMeanDb?: number; // Sentinel-1 rows (sourceCode S1_RTC)
}
export interface JobDto {
    id: string; typeCode: string; statusCode: string; params?: Record<string, unknown>; result?: Record<string, unknown>;
    error?: string; createdBy?: string; createdAt: string; startedAt?: string; finishedAt?: string;
}

// ---------------------------------------------------------------- insights (area vs official, insurance, procurement)
/** One official mandal crop-area row (Department of Agriculture, via Telangana Open Data); names kept as published. */
export interface OfficialAreaRow {
    seasonTypeCode: string; agriYear: string; districtName: string; mandalName: string; cropName: string; cropCode: string | null;
    districtCode: string | null; mandalCode: string | null; normalAreaHa: number | null; actualAreaHa: number | null; source: string; sourceUrl: string | null;
}
export interface AreaComparison {
    seasonId: string; mandalId: string; mandalName: string; districtName: string; cropCode: string;
    estimatedHa: number; officialHa?: number | null; officialNormalHa?: number | null; diffPct?: number | null;
    officialSource?: string | null; cellsTotal?: number | null; cellsInsufficient?: number | null; cellSizeM?: number | null;
    method: string; model?: string | null; modelIsExperimental: boolean; createdAt: string;
}
export interface InsuranceCheckRow {
    id: string; parcelId: string; scheme: string; externalRef: string; insuredName?: string | null; declaredCropCode: string;
    insuredAreaHa: number; sumInsured?: number | null; declaredOn: string; source: string; isSimulated: boolean;
    villageId: string; villageName: string; mandalName: string; surveyNumber: string; parcelAreaHa?: number | null;
    registerCropCode?: string | null; registerStatus?: string | null; predictedCropCode?: string | null;
    predictionStatusCode?: string | null; predictedConfidence?: number | null; openTaskCount: number;
    cropCheck: string; areaCheck: string;
}
export interface InsuranceCheckResult { rows: InsuranceCheckRow[]; byCropCheck: Record<string, number>; byAreaCheck: Record<string, number>; total: number }
export interface ProcurementRow {
    basis: "AREA_ESTIMATE" | "REGISTER" | "MODEL" | "EARLY_MODEL"; districtName: string; mandalId: string; mandalName: string; cropCode: string;
    produce: string; harvestWeek?: string | null; areaHa: number; tonnes: number; yieldTPerHa: number; yieldIsAssumption: boolean;
    calendarAreaHa: number; // part of areaHa whose harvest week comes from the crop calendar, not the satellite
}

// ---------------------------------------------------------------- farmer registry (walkthrough step 4)
export interface FarmerImportRow {
    rowNo: number; villageCode: string; surveyNumber: string; subdivision?: string | null; fullName: string; fullNameTe?: string | null;
    phone: string; passbookNumber?: string | null; aadhaarLast4?: string | null; genderCode?: string | null; tenureCode: string;
    areaHeldHa?: number | null; shareFraction?: number | null; sourceReference?: string | null;
}
export interface FarmerProblem { rowNo: number; message: string }
export interface FarmerImportResult {
    farmersCreated: number; farmersUpdated: number; landsLinked: number; landsUpdated: number; skipped: FarmerProblem[]; warnings: FarmerProblem[];
}
export interface FarmerFilter { districtId?: string | null; mandalId?: string | null; villageId?: string | null; search?: string | null }
export interface FarmerLand {
    linkId: string; parcelId: string; villageId: string; villageName: string; surveyNumber: string; subdivision?: string | null;
    tenureCode?: string | null; areaHeldHa?: number | null; shareFraction?: number | null; mapAreaHa?: number | null; linkSourceCode: string; validFrom: string;
}
export interface FarmerSummary {
    id: string; userRoleId?: string | null; fullName: string; fullNameTe?: string | null; phone?: string | null; passbookNumber?: string | null;
    aadhaarLast4?: string | null; genderCode?: string | null; language: string; villageId?: string | null; villageName?: string | null;
    mandalName?: string | null; districtName?: string | null; mandalId?: string | null; districtId?: string | null; active: boolean; lastLoginAt?: string | null; sourceReference?: string | null; lands: FarmerLand[];
}
export interface FarmerSaveReq {
    id?: string | null; fullName: string; fullNameTe?: string | null; phone: string; passbookNumber?: string | null; aadhaarLast4?: string | null;
    genderCode?: string | null; language?: string | null; villageId: string; active?: boolean | null;
}
export interface FarmerLandSaveReq { farmerId: string; parcelId: string; tenureCode: string; areaHeldHa?: number | null; shareFraction?: number | null }

// ---------------------------------------------------------------- seasons (walkthrough step 5)
export interface SeasonDetail {
    id: string; seasonCode: string; seasonName: string; seasonNameTe?: string | null; agriYear: string; startDate: string; endDate: string;
    bookingOpen: boolean; active: boolean; bookingOpenedAt?: string | null; bookingClosedAt?: string | null;
    parcelsInArea: number; parcelsBooked: number; farmersBooked: number; parcelsPredicted: number;
}

/** ml/training/readiness: verified labels vs what train.py needs (same counting rule as ml/labels). */
export interface CropReadiness {
    cropCode: string; officerVerified: number; fromRecords: number; farmerConfirmed: number; villages: number; villagesWithRecords: number; villagesWithFarmer: number;
}
/** Three tiers, each including the one before: officer/supervisor -> + past records -> + farmer-confirmed. */
export interface TrainingReadiness {
    minPerCrop: number; minVillages: number; releaseMacroF1: number; releaseMinRecall: number;
    officerVerified: number; fromRecords: number; farmerConfirmed: number; villages: number; villagesWithRecords: number; villagesWithFarmer: number;
    cropsReady: number; cropsReadyWithRecords: number; cropsReadyWithFarmer: number;
    ready: boolean; readyWithRecords: boolean; readyWithFarmer: boolean; crops: CropReadiness[];
    bySeasonType?: SeasonTypeReadiness[];
}
export interface SeasonTypeReadiness { seasonType: string; officerVerified: number; fromRecords: number; farmerConfirmed: number; cropsReady: number; cropsReadyWithRecords: number; villagesWithRecords: number; readyWithRecords: boolean; crops?: CropReadiness[] }
export interface CropRecordRow {
    rowNo: number; seasonCode: string; agriYear: string; villageCode: string; surveyNumber: string; subdivision: string | null;
    crop: string; areaHa: number | null; sowingDate: string | null; recordedByRole: string | null;
}
export interface CropRecordImportResult { batchId: string; recordsAdded: number; recordsUpdated: number; skipped: FarmerProblem[]; warnings: FarmerProblem[] }
export interface CropRecordBatch {
    batchId: string; sourceReference: string; seasons: string[]; records: number; surveyNumbers: number; villages: number;
    importedBy: string | null; importedAt: string;
}

/** Weekly satellite update of every season in progress (backend WeeklyRunner). */
export interface WeeklyRunStatus { enabled: boolean; day: string; hour: number; zone: string; nextRunAt?: string | null; lastRunAt?: string | null; lastRunSummary?: string | null; running: boolean }
export interface MlServiceStatus { configured: boolean; reachable: boolean; busy: boolean; message: string; runId?: string | null }
export interface MlRun { id: string; kind: string; state: "RUNNING" | "STOPPING" | "STOPPED" | "SUCCEEDED" | "FAILED" | string; startedAt?: string; finishedAt?: string; error?: string; result?: any; progress?: MlRunProgress }
/** Live counters of a running satellite update (from the ML service; absent for training and finished runs). */
export interface MlRunProgress { sitesTotal: number; sitesDone: number; site: number; phase: string; parcelsTotal: number; parcelsDone: number;
    scenesRead: number; scenesFailed: number; radarRead: number; radarFailed: number; elapsedMinutes?: number; minutesLeft?: number | null;
    kind?: "ingest" | "area"; scenesTotal?: number; radarTotal?: number; cellsTotal?: number; cellsDone?: number }

export interface InsuranceFileRow {
    rowNo: number; villageCode: string; surveyNumber: string; subdivision: string | null; scheme: string; policyRef: string;
    insuredName: string | null; crop: string; insuredAreaHa: number; sumInsured: number | null; declaredOn: string;
}
export interface InsuranceFileResult { added: number; updated: number; skipped: FarmerProblem[]; warnings: FarmerProblem[] }
