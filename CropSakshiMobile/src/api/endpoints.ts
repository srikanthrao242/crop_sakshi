import { post, postBody, publicPost, UserInfo } from './client';

type Simple<A> = { payload: A; message: string };
export type Season = { id: string; seasonCode: string; seasonName: string; seasonNameTe?: string; agriYear: string; bookingOpen: boolean; startDate: string; endDate: string };
export type DictEntry = { code: string; displayName: string; displayNameTe?: string };
export type ParcelSummary = {
  id: string; villageName: string; villageNameTe?: string | null; surveyNumber: string; subdivision: string; areaHa?: number; isDemo: boolean;
  farmerCropCode?: string; farmerCropCodes?: string; predictedCropCode?: string; predictedConfidence?: number;
  predictionStatusCode?: string; predictionIsIllustrative?: boolean; farmerVerifiedCropCode?: string; officerCropCode?: string;
  registerCropCode?: string; registerStatus: string; openTaskCount: number; centroidLat?: number; centroidLon?: number;
};
export type Prediction = { id: string; cropCode?: string; confidence?: number; statusCode: string; statusReason?: string; isIllustrative: boolean; evidenceCutoff: string; observationCount: number };
export type Booking = { id: string; sowingDate?: string; irrigationCode?: string; superseded: boolean; items: { cropCode: string; areaHa: number; isIntercrop: boolean }[] };
export type Verification = { id: string; sourceCode: string; decisionCode: string; cropCode: string; uploadedAt: string };
export type ParcelDetail = { summary: ParcelSummary; bookings: Booking[]; predictions: Prediction[]; verifications: Verification[] };
export type Task = {
  id: string; parcelId: string; seasonId: string; surveyNumber: string; subdivision: string; villageName: string; villageNameTe?: string | null; reasonCode: string;
  statusCode: string; priority: number; dueDate?: string; predictedCropCode?: string; farmerCropCode?: string; centroidLat?: number; centroidLon?: number;
};

export const Session = {
  login: (username: string, password: string) => publicPost<Simple<UserInfo>>('session/login', { username, password }),
  requestOtp: (phone: string) => publicPost<Simple<{ devHint?: string }>>('session/otp/request', { phone }),
  verifyOtp: (phone: string, code: string) => publicPost<Simple<UserInfo>>('session/otp/verify', { phone, code }),
  logout: () => post('session/logout', {}),
};

export const Data = {
  seasons: () => post<Simple<Season[]>>('season/list', { activeOnly: true }),
  dictionaries: () => post<Simple<Record<string, DictEntry[]>>>('dictionary/code', { codes: ['CS_CROP', 'CS_IRRIGATION', 'CS_TASK_REASON', 'CS_TASK_STATUS', 'CS_PERMISSION_GROUP'] }),
  myParcels: (seasonId: string) =>
    post<Simple<{ features: { properties: ParcelSummary }[] }>>('parcel/mine', { seasonId }).then(r => r.payload.features.map(f => f.properties)),
  parcelDetail: (parcelId: string, seasonId: string) => post<Simple<ParcelDetail>>('parcel/detail', { parcelId, seasonId }),
  myTasks: (seasonId: string) =>
    postBody<{ payload: Task[] }>('task/list', { payload: { seasonId, mine: true }, filter: {}, limit: 200, offset: 0, sort: null })
      .then(r => r.payload),
};
