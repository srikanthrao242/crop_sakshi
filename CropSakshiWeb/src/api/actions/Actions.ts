import { Paginated, PaginatedFiltered, Payload, post, axiosPublic } from "../AuthWrapper";
import * as T from "../Types";

type R<A> = Promise<T.SimpleResponse<A>>;
type P<A> = Promise<T.PaginatedResponse<A>>;
export type FeatureCollection = GeoJSON.FeatureCollection<GeoJSON.Geometry, T.ParcelSummary>;

export const SessionActions = {
    login: (username: string, password: string) =>
        axiosPublic.post("session/login", Payload({ username, password })).then(r => r.data as T.SimpleResponse<T.UserPermissionInfo>),
    logout: () => post<T.SimpleResponse<boolean>>("session/logout", {}),
};

export const DictionaryActions = {
    types: (): R<T.DictionaryTypeDto[]> => post("dictionary/type/all", Payload({})),
    byCodes: (codes: string[], includeInactive = false): R<Record<string, T.DictionaryEntry[]>> =>
        post("dictionary/code", Payload({ codes, includeInactive })),
    create: (p: { typeCode: string; code: string; displayName: string; displayNameTe?: string; description?: string; sortOrder?: number }): R<T.DictionaryEntry> =>
        post("dictionary/create", Payload(p)),
    update: (p: { id: string; displayName: string; displayNameTe?: string; description: string; sortOrder: number; active: boolean }): R<boolean> =>
        post("dictionary/update", Payload(p)),
};

export const GeographyActions = {
    districts: (): R<T.GeoUnit[]> => post("geography/districts", Payload({})),
    mandals: (districtId: string): R<T.GeoUnit[]> => post("geography/mandals", Payload({ districtId })),
    villages: (mandalId?: string): R<T.GeoUnit[]> => post("geography/villages", Payload({ mandalId })),
    seasons: (activeOnly = true): R<T.Season[]> => post("season/list", Payload({ activeOnly })),
};

export interface GeoImportReq {
    districts: { code: string; name: string; nameTe: string | null; geojson: GeoJSON.Geometry | null }[];
    mandals: { code: string; districtCode: string; name: string; nameTe: string | null; geojson: GeoJSON.Geometry | null }[];
    villages: { code: string; mandalCode: string; name: string; nameTe: string | null; geojson: GeoJSON.Geometry | null }[];
}

export const GeoImportActions = {
    importGeo: (req: GeoImportReq): R<{ districts: number; mandals: number; villages: number }> => post("geography/import", Payload(req)),
    rebuildBoundaries: (districtCodes: string[], replaceExisting = false): R<{ mandals: number; districts: number }> =>
        post("geography/boundaries/rebuild", Payload({ districtCodes, replaceExisting })),
    browse: (districtId?: string, mandalId?: string, villageId?: string): R<T.GeoBrowseResult> => post("geography/browse", Payload({ districtId, mandalId, villageId })),
    map: (districtId?: string, mandalId?: string, villageId?: string): R<GeoJSON.FeatureCollection> => post("geography/map", Payload({ districtId, mandalId, villageId })),
    search: (query: string): R<T.GeoSearchHit[]> => post("geography/search", Payload({ query })),
    logFile: (log: Omit<T.GeoFileImport, "occurredAt" | "username" | "fullName">): R<boolean> => post("geography/import/log", Payload(log)),
    history: (): R<T.GeoFileImport[]> => post("geography/import/history", Payload({})),
};

export interface ParcelImportRow {
    villageCode: string; surveyNumber: string; subdivision: string | null; geojson: GeoJSON.Geometry | null; sourceCode: string;
    sourceReference: string; sourceVersion: string | null; recordedAreaHa: number | null;
}
export const ParcelImportActions = {
    importParcels: (rows: ParcelImportRow[]): R<{ inserted: number; updated: number; outsideVillage: number; repairedGeometry: number; withoutBoundary: number;
        parcelIds: Record<string, string>; skipped: { sourceReference: string; reason: string }[] }> => post("parcel/import", Payload(rows)),
};

export interface ParcelSearch { seasonId: string; villageId?: string; mandalId?: string; surveyNumber?: string }
export interface ParcelFilter { registerStatus?: string; predictionStatusCode?: string; cropCode?: string }

export const ParcelActions = {
    search: (q: ParcelSearch, f: ParcelFilter, limit: number, offset: number): P<T.ParcelSummary> =>
        post("parcel/search", PaginatedFiltered(q, f, limit, offset)),
    map: (seasonId: string, villageId: string): R<FeatureCollection> => post("parcel/map", Payload({ seasonId, villageId })),
    detail: (parcelId: string, seasonId: string): R<T.ParcelDetail> => post("parcel/detail", Payload({ parcelId, seasonId })),
};

export const BookingActions = {
    create: (req: T.CreateBookingReq): R<T.Booking> => post("booking/create", Payload(req)),
};

export const TaskActions = {
    list: (seasonId: string, mine: boolean, filter: { statusCode?: string; reasonCode?: string; villageId?: string }, limit: number, offset: number): P<T.TaskDto> =>
        post("task/list", PaginatedFiltered({ seasonId, mine }, filter, limit, offset)),
    create: (p: { parcelId: string; seasonId: string; reasonCode: string; assigneeId?: string; dueDate?: string; priority?: number }): R<string> =>
        post("task/create", Payload(p)),
    assign: (taskId: string, assigneeId: string, dueDate?: string): R<boolean> => post("task/assign", Payload({ taskId, assigneeId, dueDate })),
    resolve: (taskId: string, cropCode: string, note: string): R<boolean> => post("task/resolve", Payload({ taskId, cropCode, note })),
    assignees: (villageId?: string): R<T.Assignee[]> => post("task/assignees", Payload({ villageId })),
    stress: (seasonId: string, statusCode?: string): R<T.StressAlert[]> => post("stress/list", Payload({ seasonId, statusCode })),
    stressAssign: (alertId: string, assigneeId: string, dueDate?: string): R<string> => post("stress/assign", Payload({ alertId, assigneeId, dueDate })),
    stressDismiss: (alertId: string, note: string): R<boolean> => post("stress/dismiss", Payload({ alertId, note })),
    areaStress: (seasonId: string): R<T.AreaStressAlert[]> => post("stress/area/list", Payload({ seasonId })),
    areaStressAction: (alertId: string, action: "NOTED" | "DISMISSED", note: string): R<boolean> => post("stress/area/action", Payload({ alertId, action, note })),
};

export const DashboardActions = {
    summary: (seasonId: string, scope: { districtId?: string; mandalId?: string; villageId?: string }): R<T.DashboardSummary> =>
        post("dashboard/summary", Payload({ seasonId, ...scope })),
};

export const PredictionActions = {
    models: (): R<T.ModelVersion[]> => post("prediction/models", Payload({})),
};

export const UserActions = {
    list: (filter: { search?: string; groupCode?: string; active?: boolean }, limit: number, offset: number): P<T.UserSummary> =>
        post("user/list", Paginated(filter, limit, offset)),
    create: (req: T.CreateUserReq): R<T.UserSummary> => post("user/create", Payload(req)),
    update: (req: { id: string; fullName: string; fullNameTe?: string; phone?: string; email?: string; language: string; active: boolean }): R<T.UserSummary> =>
        post("user/update", Payload(req)),
    resetPassword: (id: string, newPassword: string): R<boolean> => post("user/password/reset", Payload({ id, newPassword })),
    setScope: (req: { userId: string; scopeLevel: string; districtId?: string; mandalId?: string; villageIds?: string[] }): R<T.UserSummary> =>
        post("user/scope/set", Payload(req)),
};

export const PermissionActions = {
    groups: (): R<T.PermissionGroup[]> => post("permission/groups", Payload({})),
    all: (): R<T.PermissionInfo[]> => post("permission/all", Payload({})),
    ofGroup: (groupId: string): R<T.PermissionInfo[]> => post("permission/group/permissions", Payload(groupId)),
    assign: (groupId: string, permissionId: string): R<boolean> => post("permission/group/assign", Payload({ groupId, permissionId })),
    remove: (groupId: string, permissionId: string): R<boolean> => post("permission/group/remove", Payload({ groupId, permissionId })),
    audit: (entity: string | undefined, limit: number, offset: number): P<T.AuditEntry> => post("audit/list", Paginated({ entity }, limit, offset)),
};

export const SatelliteActions = {
    series: (seasonId: string, parcelIds: string[]): R<T.FeaturePoint[]> => post("ml/features/series", Payload({ seasonId, parcelIds })),
    jobs: (typeCode?: string, limit = 50): R<T.JobDto[]> => post("ml/job/list", Payload({ typeCode, limit })),
    readiness: (seasonIds?: string[]): R<T.TrainingReadiness> =>
        post("ml/training/readiness", Payload({ seasonIds: seasonIds ?? null, includeFarmerConfirmed: true, includeRecords: true })),
};

/** Start ML work from the web; the backend forwards to the geo/ML service. */
export const MlServiceActions = {
    status: (): R<T.MlServiceStatus> => post("ml/service/status", Payload({})),
    weekly: (): R<T.WeeklyRunStatus> => post("ml/service/weekly", Payload({})),
    runSeason: (seasonId: string, villageIds: string[] | null, reprocess = false): R<T.MlRun> =>
        post("ml/service/run-season", Payload({ seasonId, villageIds, reprocess, predict: null })),
    train: (includeRecords: boolean, includeFarmerConfirmed: boolean, seasonIds: string[] | null = null): R<T.MlRun> =>
        post("ml/service/train", Payload({ seasonIds, includeRecords, includeFarmerConfirmed })),
    runArea: (seasonId: string, mandalId: string, cellM = 100): R<T.MlRun> => post("ml/service/run-area", Payload({ seasonId, mandalId, cellM })),
    run: (id: string): R<T.MlRun> => post("ml/service/run", Payload(id)),
    stop: (id: string): R<T.MlRun> => post("ml/service/stop", Payload(id)),
};

/** Past-season crop records imported as extra training labels (never verifications or bookings). */
export const CropRecordActions = {
    importRows: (rows: T.CropRecordRow[], sourceReference: string, batchId?: string | null): R<T.CropRecordImportResult> =>
        post("ml/records/import", Payload({ rows, sourceReference, batchId: batchId ?? null })),
    batches: (): R<T.CropRecordBatch[]> => post("ml/records/batches", Payload({})),
    withdraw: (batchId: string): R<number> => post("ml/records/withdraw", Payload(batchId)),
};

export const InsightActions = {
    areaComparison: (seasonId?: string): R<T.AreaComparison[]> => post("stats/area-comparison", Payload({ seasonId })),
    importOfficial: (rows: T.OfficialAreaRow[]): R<{ written: number }> => post("stats/official/import", Payload(rows)),
    insuranceUpload: (req: { seasonId: string; rows: T.InsuranceFileRow[]; source: string; isSimulated: boolean }): R<T.InsuranceFileResult> =>
        post("insurance/upload", Payload(req)),
    insurance: (seasonId: string, f: { cropCheck?: string; areaCheck?: string; villageId?: string }): R<T.InsuranceCheckResult> =>
        post("insurance/check", Payload({ seasonId, ...f })),
    procurement: (seasonId: string, cropCode?: string): R<T.ProcurementRow[]> => post("procurement/forecast", Payload({ seasonId, cropCode })),
};

export const FarmerActions = {
    list: (filter: T.FarmerFilter, limit: number, offset: number): P<T.FarmerSummary> => post("farmer/list", Paginated(filter, limit, offset)),
    get: (id: string): R<T.FarmerSummary> => post("farmer/get", Payload(id)),
    importRows: (rows: T.FarmerImportRow[], sourceReference?: string | null): R<T.FarmerImportResult> =>
        post("farmer/import", Payload({ rows, sourceReference: sourceReference ?? null })),
    save: (req: T.FarmerSaveReq): R<T.FarmerSummary> => post("farmer/save", Payload(req)),
    saveLand: (req: T.FarmerLandSaveReq): R<T.FarmerSummary> => post("farmer/land/save", Payload(req)),
    endLand: (linkId: string): R<T.FarmerSummary> => post("farmer/land/end", Payload({ linkId })),
    logFile: (log: Omit<T.GeoFileImport, "occurredAt" | "username" | "fullName">): R<boolean> => post("farmer/import/log", Payload(log)),
    history: (): R<T.GeoFileImport[]> => post("farmer/import/history", Payload({})),
};

export const SeasonActions = {
    list: (includeRetired = false): R<T.SeasonDetail[]> => post("season/admin/list", Payload({ includeRetired })),
    create: (req: { seasonCode: string; agriYear: string; startDate: string; endDate: string }): R<T.SeasonDetail> => post("season/create", Payload(req)),
    update: (req: { id: string; startDate: string; endDate: string; active: boolean }): R<T.SeasonDetail> => post("season/update", Payload(req)),
    setBooking: (id: string, open: boolean): R<T.SeasonDetail> => post("season/booking", Payload({ id, open })),
};
