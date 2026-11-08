export interface ISMSSession {
  id: string;
  userRoleId: string;
  tenantId: string;
  sessionToken: ISessionToken;
  refreshToken: IRefreshToken;
  sessionExpires: Date;
  refreshExpires: Date;
  permissions: string[];
  society: ISociety;
  valid: boolean;
}
export interface ISessionToken {
  token: string;
}
export interface IRefreshToken {
  token: string;
}
export interface ISociety {
  id?: string;
  title?: string;
  dateOfRegistration?: Date;
  active?: boolean;
  contactAddressId?: string;
  street1?: string;
  street2?: string;
  city?: string;
  zipCode?: string;
  stateId?: string;
  stateCode?: string;
  stateDisplayName?: string;
  countryId?: string;
  countryCode?: string;
  countryDisplayName?: string;
  emailId?: string;
  email?: string;
  phoneId?: string;
  phone?: string;
}
export interface IUser {
  userRoleId?: string;
  personId?: string;
  username?: string;
  email?: string;
  phone?: string;
  active?: boolean;
  title?: string;
  firstName?: string;
  middleName?: string;
  lastName?: string;
  credentials?: string;
  suffix?: string;
  dictGenderId?: string;
  genderDisplayName?: string;
  genderDescription?: string;
  genderCode?: string;
  dictEducationLevelId?: string;
  educationLevelDisplayName?: string;
  educationLevelDescription?: string;
  educationLevelCode?: string;
  dictEthnicityId?: string;
  ethnicityDisplayName?: string;
  ethnicityDescription?: string;
  ethnicityCode?: string;
  dictRaceId?: string;
  raceDisplayName?: string;
  raceDescription?: string;
  raceCode?: string;
  dictMaritalStatusId?: string;
  maritalStatusDisplayName?: string;
  maritalStatusDescription?: string;
  maritalStatusCode?: string;
  dateOfBirth?: Date;
  street1?: string;
  street2?: string;
  city?: string;
  dictStateId?: string;
  dictStateCode?: string;
  dictStateDisplayName?: string;
  zipCode?: string;
  dictCountryId?: string;
  dictCountryCode?: string;
  dictCountryDisplayName?: string;
  locked?: boolean;
}
export interface ICreateUserRequestByAdmin {
  token: string;
  firstName?: string;
  lastName?: string;
  middleName?: string;
  username: string;
  password: string;
}
export interface IPermission {
  userRoleId: string;
  permissionGroupId: string;
  permissionGroupCode: string;
  permissionGroupDescription: string;
  permissionGroupDisplayName: string;
  permissionId: string;
  permissionCode: string;
  permissionDescription: string;
  permissionDisplayName: string;
}
export interface IUserRole {
  id: string;
  personId: string;
  username: string;
  secure?: string;
  dictPermissionGroupId?: string;
  active: boolean;
}
export interface IPermissionGroup {
  id: string;
  code: string;
  displayName: string;
  description: string;
  permissions: IPermissions[];
}
export interface IUserPermissionInfo {
  id: string;
  userRoleId: string;
  userRole: IUserRole;
  sessionToken: ISessionToken;
  refreshToken: IRefreshToken;
  sessionExpires: Date;
  refreshExpires: Date;
  valid: boolean;
  permissionGroup?: IPermissionGroup;
  permissionInfo: IPermission[];
  tenantId: string;
  society: ISociety;
  passwordExpiresIn?: any;
}
export interface IPermissions {
  id: string;
  code: string;
  displayName: string;
  description: string;
}
export interface ISocietyData {
  id?: string;
  title?: string;
  dateOfRegistration?: Date;
  active?: boolean;
  contactAddress: ISocietyContactsAddress[];
  contactEmail: ISocietyContactEmail[];
  contactPhone: ISocietyContactPhone[];
}
export interface ISocietyContactsAddress {
  societyId?: string;
  contactAddressId?: string;
  dictAddressTypeId?: string;
  dictAddressTypeCode?: string;
  dictAddressTypeDisplayName?: string;
  street1?: string;
  street2?: string;
  city?: string;
  zipCode?: string;
  stateId?: string;
  stateCode?: string;
  stateDisplayName?: string;
  countryId?: string;
  countryCode?: string;
  countryDisplayName?: string;
  isPrimary?: boolean;
}
export interface ISocietyContactEmail {
  societyId?: string;
  emailId?: string;
  email?: string;
  isPrimary?: boolean;
  dictEmailTypeId?: string;
  dictEmailTypeCode?: string;
  dictEmailTypeDescription?: string;
  dictEmailTypeDisplayName?: string;
}
export interface ISocietyContactPhone {
  societyId?: string;
  phoneId?: string;
  phone?: string;
  isPrimary?: boolean;
  dictPhoneTypeId?: string;
  dictPhoneTypeCode?: string;
  dictPhoneTypeDescription?: string;
  dictPhoneTypeDisplayName?: string;
}
export interface IPersonContact {
  person: string;
}
export interface IAddContactEmailReq {
  contactsTo: IContactsTo;
  dictEmailTypeId: string;
  email: string;
  isPrimary: boolean;
}

export type IContactsTo = IPersonContact | ISocietyContact;
export interface ISocietyContact {
  society: string;
}
export interface IUpdateContactEmailReq {
  id: string;
  contactsTo: IContactsTo;
  dictEmailTypeId: string;
  email: string;
  isPrimary: boolean;
}
export interface IDeleteContactEmailReq {
  contactsTo: IContactsTo;
  id: string;
}
export interface IAddContactPhoneReq {
  contactsTo: IContactsTo;
  dictPhoneTypeId: string;
  phone: string;
  isPrimary: boolean;
}
export interface IUpdateContactPhoneReq {
  id: string;
  contactsTo: IContactsTo;
  dictPhoneTypeId: string;
  phone: string;
  isPrimary: boolean;
}
export interface IDeleteContactPhoneReq {
  contactsTo: IContactsTo;
  id: string;
}
export interface IAddContactAddressReq {
  contactsTo: IContactsTo;
  dictAddressTypeId: string;
  street1?: string;
  street2?: string;
  city?: string;
  zipCode?: string;
  stateId?: string;
  countryId?: string;
  isPrimary: boolean;
}
export interface IUpdateContactAddressReq {
  id: string;
  contactsTo: IContactsTo;
  dictAddressTypeId: string;
  street1?: string;
  street2?: string;
  city?: string;
  zipCode?: string;
  stateId?: string;
  countryId?: string;
  isPrimary: boolean;
}
export interface IDeleteContactAddressReq {
  contactsTo: IContactsTo;
  id: string;
}
export interface IContactsAddressData {
  contactAddressId?: string;
  dictAddressTypeId?: string;
  dictAddressTypeCode?: string;
  dictAddressTypeDisplayName?: string;
  street1?: string;
  street2?: string;
  city?: string;
  zipCode?: string;
  stateId?: string;
  stateCode?: string;
  stateDisplayName?: string;
  countryId?: string;
  countryCode?: string;
  countryDisplayName?: string;
  isPrimary?: boolean;
}
export interface IContactEmailData {
  emailId?: string;
  email?: string;
  isPrimary?: boolean;
  dictEmailTypeId?: string;
  dictEmailTypeCode?: string;
  dictEmailTypeDescription?: string;
  dictEmailTypeDisplayName?: string;
}
export interface IContactPhoneData {
  phoneId?: string;
  phone?: string;
  isPrimary?: boolean;
  dictPhoneTypeId?: string;
  dictPhoneTypeCode?: string;
  dictPhoneTypeDescription?: string;
  dictPhoneTypeDisplayName?: string;
}
export interface IUpdateSocietyData {
  id: string;
  title: string;
  dateOfRegistration: Date;
  active: boolean;
}
export interface IBlocks {
  id: string;
  name: string;
  numberOfHouses: number;
  numberOfFloors?: number;
  area?: string;
  areaUnits?: string;
  createdDate?: Date;
  active?: boolean;
}
export interface IHouse {
  id?: string;
  name?: string;
  number?: number;
  houseGroup?: string;
  floor?: string;
  area?: string;
  areaUnits?: string;
  blockId?: string;
  occupiedBy?: string;
  ownerId?: string;
  active?: boolean;
  createdDate?: Date;
  floorNumber?: number;
  dictAreaUnitsDisplayName?: string;
  blockName?: string;
  occupiedByUser?: string;
  ownerUser?: string;
  dictHouseStatusId?: string;
  dictHouseStatusDisplayName?: string;
  dictHouseStatusDescription?: string;
  dictHouseStatusCode?: string;
  parking: IParkingSlots[];
}
export interface IParkingSlots {
  id: string;
  parkingSlot: string;
  parkingType?: string;
  parkingTypeDisplayName?: string;
  parkingTypeCode?: string;
  vehicleNumber?: string;
  ownerId: string;
  occupiedBy: string;
  status?: string;
  statusDisplayName?: string;
  statusCode?: string;
  active: boolean;
  updatedAt: Date;
  createdAt: Date;
}
export interface IAddHouseReq {
  name?: string;
  number: number;
  houseGroup: string;
  floor?: string;
  area?: string;
  areaUnits?: string;
  blockId?: string;
  occupiedBy?: string;
  ownerId: string;
  active?: boolean;
}
export interface IUpdateHouseReq {
  id: string;
  name?: string;
  number: number;
  houseGroup: string;
  floor?: string;
  area?: string;
  areaUnits?: string;
  blockId?: string;
  occupiedBy?: string;
  ownerId: string;
  active?: boolean;
}
export interface IUserLoginReq {
  societyId: string;
  contactEmail: string;
  contactPhone: string;
  dictPermissionGroupId: string;
  isRegistered?: any;
  valid?: any;
}
export interface IUpdateUserRequest {
  userRoleId: string;
  personId: string;
  firstName?: string;
  title?: string;
  lastName?: string;
  middleName?: string;
  dateOfBirth?: Date;
  dictGenderId?: string;
  dictEducationLevelId?: string;
  dictMaritalStatusId?: string;
  dictEthnicityId?: string;
  dictRaceId?: string;
  secure?: string;
}
export interface IAddExpensesReq {
  description: string;
  expensesCategory: string;
  expensesType: string;
  appliesTo: string;
  blockId?: string;
  houseId?: string;
  amount: number;
  active: boolean;
  spendDate: Date;
}
export interface IUpdateExpensesReq {
  id: string;
  description: string;
  expensesCategory: string;
  expensesType: string;
  appliesTo: string;
  blockId?: string;
  houseId?: string;
  amount: number;
  active: boolean;
  spendDate: Date;
}
export interface IFilterSubscription {
  id?: string;
  displayName?: string;
  subscriptionsCategoryDisplayName?: string;
  subscriptionsTypeDisplayName?: string;
  validity?: IValidity;
  active?: boolean;
  amount?: IAmountRange;
  month?: any;
  year?: any;
}
export interface IValidity {
  from: Date;
  to: Date;
}
export interface IAmountRange {
  from: number;
  to: number;
}
export interface IAddSubscriptionReq {
  displayName: string;
  description: string;
  subscriptionsCategory: string;
  subscriptionsType: string;
  amount: number;
  active: boolean;
  validStart: Date;
  validEnd?: Date;
}
export interface IUpdateSubscriptionsReq {
  id: string;
  displayName: string;
  description: string;
  subscriptionsCategory: string;
  subscriptionsType: string;
  amount: number;
  active: boolean;
  validStart: Date;
  validEnd?: Date;
}
export interface ISubscriptions {
  id?: string;
  displayName?: string;
  description?: string;
  subscriptionCategory?: string;
  subscriptionCategoryCode?: string;
  subscriptionCategoryDescription?: string;
  subscriptionCategoryDisplayName?: string;
  subscriptionType?: string;
  subscriptionTypeCode?: string;
  subscriptionTypeDescription?: string;
  subscriptionTypeDisplayName?: string;
  amount?: number;
  active?: boolean;
  validStart?: Date;
  validEnd?: Date;
  createdDate?: Date;
}
export interface IGetFilterWaterReadingsReq {
  month?: any;
  year?: any;
  blockId?: string;
  houseId?: string;
  houseNumber?: number;
  blockName?: string;
}
export interface IAddWaterReadingsReq {
  houseId: string;
  reading: number;
  isOverride: boolean;
  month: number;
  year: number;
}
export interface IUpdateWaterReadingsReq {
  id: string;
  houseId: string;
  reading: number;
  isOverride: boolean;
  month: number;
  year: number;
}
export interface IWaterReadings {
  id: string;
  houseId: string;
  houseNumber: number;
  blockId: string;
  costPerMl: number;
  globalCostPerMl: number;
  reading: number;
  consumption: number;
  waterBill: number;
  previousReading: number;
  month: number;
  year: number;
  createdAt: Date;
  updatedAt: Date;
  isOverride: boolean;
}
export interface IWaterReadingSettings {
  id: string;
  blockId: string;
  costPerMl: number;
  previousMonth?: any;
  previousYear?: any;
  previousCostPerMl?: any;
  month: number;
  year: number;
  createdAt: Date;
}
export interface IUserBalanceReq {
  userRoleId: string;
  monthYear: IMonthYear;
}
export interface IMonthYear {
  month: number;
  year: number;
}
export interface IBalanceResponse {
  id: string;
  total: number;
  expenses: IExpenses[];
  subscriptions: ISubscriptions[];
  consumption?: number;
  waterBill?: number;
  maintenance?: number;
  pendingBills: number;
  totalBillsReceived: number;
  savings: number;
  houseMaintenanceByArea: IHouseMaintenanceByArea[];
}
export interface IExpenses {
  id?: string;
  description?: string;
  expensesCategory?: string;
  dictExpensesCategoryTypeCode?: string;
  dictExpensesCategoryTypeDescription?: string;
  dictExpensesCategoryTypeDisplayName?: string;
  expensesType?: string;
  dictExpensesTypeCode?: string;
  dictExpensesTypeDescription?: string;
  dictExpensesTypeDisplayName?: string;
  appliesTo?: string;
  blockId?: string;
  houseId?: string;
  houseNumber?: number;
  blockName?: string;
  amount?: number;
  active?: boolean;
  spendDate?: Date;
  createdDate?: Date;
}
export interface IHouseMaintenanceByArea {
  id?: string;
  totalCost?: any;
  houseId?: string;
  hMAreaUnitsDisplayName?: string;
  dictAreaUnitsDisplayName?: string;
  cost?: number;
}
export interface IAssignPermissionToPermissionGroup {
  permissionId: string;
  permissionGroupId: string;
  startDate?: Date;
  endDate?: Date;
}
export interface IRemovePermissionFromPermissionGroup {
  permissionGroupId: string;
  permissionId: string;
}
export interface IChatMessages {
  id: string;
  user: IUser;
  recipientId?: string;
  replyToId?: string;
  group?: IChatMessageGroup;
  content?: string;
  contentType?: string;
  attachment: IChatAttachment[];
  createdAt?: Date;
}
export interface IChatMessageGroup {
  id: string;
  name: string;
  createdBy?: string;
}
export interface IChatAttachment {
  fileContent?: string;
  fileType?: string;
}
export interface ISendMessage {
  senderId?: string;
  recipientId?: string;
  groupId?: string;
  replyToId?: string;
  content: string;
  contentType: string;
}
export interface IFetchMessagesInGroup {
  groupId: string;
}
export interface ITransaction {
  id: string;
  billingId: string;
  description: string;
  received: number;
  paymentId?: string;
  orderId?: string;
  status: string;
  dateTime: Date;
}
export interface IAssignUserTaskReq {
  taskId: string;
  userId: string;
  startDate: Date;
  endDate: Date;
  approvedBy: string;
  blockId: string;
}
export interface IUpdateUserTaskAssignmentReq {
  id: string;
  taskId: string;
  userId: string;
  startDate: Date;
  endDate: Date;
  dictWorkStatusId: string;
  approvedBy: string;
  blockId: string;
  active: boolean;
}
export interface IVUserTask {
  id?: string;
  taskId?: string;
  userId?: string;
  startDate?: Date;
  endDate?: Date;
  dictWorkStatusId?: string;
  dictWorkStatusDisplayName?: string;
  dictWorkStatusDescripton?: string;
  approvedBy?: string;
  blockId?: string;
  active?: boolean;
  createdAt?: Date;
  displayName?: string;
  description?: string;
  workTypeId?: string;
  workTypeDisplayName?: string;
  workTypeDescription?: string;
  workDurationId?: string;
  workDurationDisplayName?: string;
  workDurationDescription?: string;
  assignedUserId?: string;
  assignedUser?: string;
  approverUser?: string;
  approverUserId?: string;
  workApprovalStatusId?: string;
  workApprovalStatusDisplayName?: string;
  workApprovalStatusDescription?: string;
  taskTrackingId?: string;
}
export interface IAddSocietyBankDetailsReq {
  accountHolderName: string;
  email: string;
  phoneNumber: string;
  bankName: string;
  accountNumber: string;
  ifsc: string;
}
export interface IUpdateSocietyBankDetailsReq {
  id: string;
  bankName: string;
  accountNumber: string;
  ifsc: string;
  active: boolean;
}
export interface IHouseMaintenanceSettings {
  id: string;
  blockId: string;
  cost: number;
  dictAreaUnitId: string;
  previousMonth?: any;
  previousYear?: any;
  previousCostPerMl?: any;
  month: number;
  year: number;
  createdAt: Date;
}
export interface IBills {
  id: string;
  description?: string;
  house: IHouse;
  year: number;
  month: number;
  totalBill: number;
  pendingBill: number;
  dateTime: Date;
  transactions: ITransaction[];
}
export interface IHouseTenants {
  id: string;
  houseId: string;
  rentalPrice: number;
  availableFrom?: Date;
  leaseStartDate: Date;
  leaseEndDate?: Date;
  securityDeposit?: number;
  tenantId?: string;
  createdDate: Date;
  tenantUsername?: string;
}
export interface IUpdateHouseRentalRequest {
  id: string;
  houseId: string;
  rentalPrice: number;
  availableFrom: Date;
  leaseStartDate: Date;
  leaseEndDate?: Date;
  securityDeposit?: number;
  tenantId?: string;
}
export interface IHouseSales {
  id: string;
  houseId: string;
  availableFrom?: Date;
  saleDate?: Date;
  buyerId?: string;
  buyerUsername?: string;
}
