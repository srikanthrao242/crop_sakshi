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

export interface ParcelSearch { seasonId: string; villageId?: string; mandalId?: string; surveyNumber?: string }
export interface ParcelFilter { registerStatus?: string; predictionStatusCode?: string; cropCode?: string }

export const ParcelActions = {
    search: (q: ParcelSearch, f: ParcelFilter, limit: number, offset: number): P<T.ParcelSummary> =>
        post("parcel/search", PaginatedFiltered(q, f, limit, offset)),
    map: (seasonId: string, villageId: string): R<FeatureCollection> => post("parcel/map", Payload({ seasonId, villageId })),
    detail: (parcelId: string, seasonId: string): R<T.ParcelDetail> => post("parcel/detail", Payload({ parcelId, seasonId })),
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
};

export const InsightActions = {
    areaComparison: (seasonId?: string): R<T.AreaComparison[]> => post("stats/area-comparison", Payload({ seasonId })),
    insurance: (seasonId: string, f: { cropCheck?: string; areaCheck?: string; villageId?: string }): R<T.InsuranceCheckResult> =>
        post("insurance/check", Payload({ seasonId, ...f })),
    procurement: (seasonId: string, cropCode?: string): R<T.ProcurementRow[]> => post("procurement/forecast", Payload({ seasonId, cropCode })),
};
