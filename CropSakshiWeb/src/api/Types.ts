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

export interface GeoUnit { id: string; name: string; nameTe?: string; lgdCode?: string; parentId?: string; isDemo: boolean }
export interface Season {
    id: string; seasonCode: string; seasonName: string; seasonNameTe?: string; agriYear: string;
    startDate: string; endDate: string; bookingOpen: boolean; active: boolean;
}

export type RegisterStatus = "RESOLVED" | "OFFICER_VERIFIED" | "FARMER_CONFIRMED" | "DISPUTED" | "AWAITING_FARMER" | "REPORTED_ONLY" | "NO_DATA";

export interface ParcelSummary {
    id: string; villageId: string; villageName: string; surveyNumber: string; subdivision: string; areaHa?: number;
    isDemo: boolean; farmerCropCode?: string; farmerCropCodes?: string; predictedCropCode?: string;
    predictedConfidence?: number; predictionStatusCode?: string; predictionIsIllustrative?: boolean;
    farmerVerifiedCropCode?: string; officerCropCode?: string; registerCropCode?: string;
    registerStatus: RegisterStatus; openTaskCount: number; centroidLat?: number; centroidLon?: number;
}
export interface ParcelFarmer { farmerId: string; name: string; nameTe?: string; phoneMasked?: string; linkSource: string; shareFraction?: number }
export interface BookingItem { cropCode: string; areaHa: number; isIntercrop: boolean }
export interface Booking {
    id: string; parcelId: string; seasonId: string; reportedBy: string; reportedByName?: string; sowingDate?: string;
    irrigationCode?: string; notes?: string; superseded: boolean; items: BookingItem[]; createdAt: string;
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
    id: string; parcelId: string; seasonId: string; surveyNumber: string; subdivision: string; villageName: string;
    reasonCode: string; statusCode: string; priority: number; assignedTo?: string; assignedToName?: string; dueDate?: string;
    predictedCropCode?: string; farmerCropCode?: string; resolutionCropCode?: string; resolutionNote?: string;
    centroidLat?: number; centroidLon?: number; createdAt: string;
}
export interface StressAlert {
    id: string; parcelId: string; surveyNumber: string; subdivision: string; villageName: string; metric: string;
    observedValue?: number; expectedValue?: number; zScore?: number; comparisonBasis?: string; statusCode: string;
    taskId?: string; isIllustrative: boolean; createdAt: string;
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
    password?: string; language?: string; scopeLevel: string; districtId?: string; mandalId?: string; villageId?: string;
}
export interface PermissionGroup { id: string; code: string; displayName: string; displayNameTe?: string; description: string }
export interface PermissionInfo { id: string; code: string; displayName: string; description: string }
export interface AuditEntry {
    id: string; occurredAt: string; actorId?: string; actorUsername?: string; actorName?: string; action: string;
    entity: string; entityId?: string; detail?: unknown;
}
export interface ModelVersion { id: string; name: string; version: string; algorithm: string; cropClasses: string[]; isExperimental: boolean; trainingData?: string; createdAt: string }

// ---------------------------------------------------------------- Satellite evidence / ML jobs
export interface FeaturePoint {
    parcelId: string; observationId: string; sceneId: string; acquiredAt: string; sourceCode: string;
    validPixels: number; interiorPixels?: number; cloudFraction?: number; ndviMedian?: number; ndviMean?: number;
    ndwiMean?: number; eviMean?: number; extra?: { lswiMean?: number; waterFraction?: number }; qualityOk: boolean;
}
export interface JobDto {
    id: string; typeCode: string; statusCode: string; params?: Record<string, unknown>; result?: Record<string, unknown>;
    error?: string; createdBy?: string; createdAt: string; startedAt?: string; finishedAt?: string;
}

// ---------------------------------------------------------------- insights (area vs official, insurance, procurement)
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
    basis: "AREA_ESTIMATE" | "REGISTER" | "MODEL"; districtName: string; mandalId: string; mandalName: string; cropCode: string;
    produce: string; harvestWeek?: string | null; areaHa: number; tonnes: number; yieldTPerHa: number; yieldIsAssumption: boolean;
}
