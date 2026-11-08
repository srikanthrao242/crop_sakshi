

export interface IAccountHolderDetails {
	id: string,
	name: string,
	contact: string,
	type: string,
	accountType: string,
	referenceId?: string,
	razorContactId?: string,
	fundAccountId?: string,
	notes?: object,
	createdAt: Date
}

export interface IBilling {
	id: string,
	description: string,
	houseId: string,
	totalBill: string,
	year: number,
	month: number,
	dateTime: Date
}

export interface IBillingStatus {
	id: string,
	billingId: string,
	description: string,
	remainingPayment: string,
	totalReceivedPayment: string,
	lastReceivedPayment: string,
	updatedDateTime: Date
}

export interface IBlockHasSubscriptions {
	subscriptionsId: string,
	blockId: string,
	distribute: boolean
}

export interface IBlocks {
	id: string,
	name: string,
	numberOfHouses: number,
	numberOfFloors?: number,
	area?: string,
	areaUnits?: string,
	active?: boolean,
	createdDate: Date
}

export interface IChatAttachments {
	id: string,
	messageId?: string,
	fileContent?: string,
	fileType?: string
}

export interface IChatGroupMembers {
	groupId: string,
	userId: string
}

export interface IChatGroups {
	id: string,
	name: string,
	createdBy?: string
}

export interface IChatMessages {
	id: string,
	senderId?: string,
	recipientId?: string,
	groupId?: string,
	replyToId?: string,
	content?: string,
	contentType?: string,
	timestamp?: Date
}

export interface IConfiguration {
	id: string,
	confKey: string,
	value?: string,
	additionalFields?: object
}

export interface IContactAddress {
	id: string,
	dictAddressTypeId: string,
	street1?: string,
	street2?: string,
	city?: string,
	dictStateId?: string,
	zipCode?: string,
	dictCountryId?: string,
	isPrimary: boolean
}

export interface IContactEmail {
	id: string,
	dictEmailTypeId: string,
	email?: string,
	isPrimary: boolean
}

export interface IContactPhone {
	id: string,
	dictPhoneTypeId: string,
	phone?: string,
	isPrimary: boolean
}

export interface IDictAddressType {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictAppliesToTypes {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictAreaUnits {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictCountries {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictDocumentStatusType {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictEducationLevel {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictEmailType {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictEthnicity {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictExpensesCategoryTypes {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictExpensesTypes {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictGender {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictHouseGroupTypes {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictHouseStatus {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictMaritalStatus {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictMeetingParticipantRole {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictMeetingType {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictParkingStatus {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictParkingTypes {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictParticipantJoinStatus {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictPdfTypes {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictPermission {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictPermissionGroup {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictPhoneType {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictRace {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictStates {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictWorkApprovalStatus {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictWorkDuration {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictWorkStatus {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictWorkTypes {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictionary {
	id: string,
	code: string,
	description: string,
	displayName: string,
	dictionaryTypeId: string,
	active: boolean,
	inactivateDate?: Date
}

export interface IDictionaryType {
	id: string,
	code: string,
	description: string,
	displayName?: string,
	createdDate: Date,
	systemGenerated: boolean,
	startDate?: Date,
	endDate?: Date,
	tableName: string
}

export interface IEventNotification {
	id: string,
	userRoleId: string,
	referenceId?: string,
	createdDate: Date,
	updatedDate: Date,
	active?: boolean,
	displayMessage?: string,
	reason?: string,
	dueDate?: Date,
	inactiveDate?: Date,
	image?: string
}

export interface IExpenses {
	id: string,
	description: string,
	expensesCategory: string,
	expensesType: string,
	appliesTo: string,
	blockId?: string,
	houseId?: string,
	amount: string,
	active: boolean,
	spendDate: Date,
	createdDate: Date
}

export interface IFileChunks {
	chunkId: string,
	fileId: string,
	chunkNumber: number,
	chunkData: string
}

export interface IFilePermissions {
	permissionId: string,
	fileId: string,
	userId: string,
	accessLevel: string
}

export interface IFiles {
	fileId: string,
	fileName: string,
	displayname: string,
	title: string,
	active: boolean,
	status: string,
	ownerId: string,
	totalChunks: number,
	createdAt?: Date
}

export interface IFloorHasSubscriptions {
	subscriptionsId: string,
	floorId: string,
	distribute: boolean
}

export interface IFloors {
	id: string,
	number: number,
	blockId: string,
	active?: boolean,
	createdDate: Date
}

export interface IGeoFence {
	id: string,
	createdAt: Date,
	updatedAt: Date,
	createdBy: string,
	updatedBy: string,
	geo: string,
	active: boolean
}

export interface IHouse {
	id: string,
	name?: string,
	number: number,
	houseGroup: string,
	floor?: string,
	area?: string,
	areaUnits?: string,
	blockId?: string,
	occupiedBy?: string,
	ownerId: string,
	active?: boolean,
	createdDate: Date,
	dictHouseStatusId: string
}

export interface IHouseHasSubscriptions {
	subscriptionsId: string,
	houseId: string
}

export interface IHouseMaintenanceSettings {
	id: string,
	blockId: string,
	houseId?: string,
	month: number,
	year: number,
	cost: string,
	dictAreaUnitId: string,
	updatedAt: Date,
	createdAt: Date
}

export interface IHouseOwnershipHistory {
	id: string,
	houseId: string,
	ownerId: string,
	startDate: Date,
	endDate?: Date
}

export interface IHouseRentalDetails {
	id: string,
	houseId: string,
	rentalPrice: string,
	leaseStartDate: Date,
	leaseEndDate?: Date,
	securityDeposit?: string,
	tenantId?: string,
	createdDate: Date,
	availableFrom?: Date
}

export interface IHouseSalesDetails {
	id: string,
	houseId: string,
	salePrice?: string,
	buyerId?: string,
	saleDate?: Date,
	createdDate: Date,
	availableFrom?: Date
}

export interface IInvoices {
	id: string,
	totalMonthlyExpenses: string,
	totalMonthlyBill: string,
	lastReceivedAmount: string,
	year: number,
	month: number,
	remainingAmount: string,
	blockId: string,
	dateTime: Date,
	active: boolean
}

export interface INotifications {
	id: string,
	userId: string,
	message: string,
	isRead?: boolean,
	createdAt?: Date
}

export interface IParking {
	id: string,
	houseId: string,
	parkingSlot: string,
	parkingType?: string,
	vehicleNumber?: string,
	ownerId: string,
	occupiedBy: string,
	status?: string,
	active?: boolean,
	updatedDate: Date,
	createdDate: Date
}

export interface IParticipants {
	id: string,
	meetingId?: string,
	userId?: string,
	dictMeetingParticipantRoleId: string,
	dictParticipantJoinStatusId: string,
	joinedAt?: Date,
	createdDate?: Date
}

export interface IPermissionGroupHasPermission {
	dictPermissionGroupId: string,
	dictPermissionId: string,
	startDate?: Date,
	endDate?: Date
}

export interface IProposals {
	id: string,
	meetingId?: string,
	title: string,
	createdBy?: string,
	description?: string,
	createdDate: Date
}

export interface IProposalsComments {
	id: string,
	proposalId?: string,
	content: string,
	commentedBy?: string,
	createdAt?: Date
}

export interface IProposalsRatings {
	id: string,
	proposalId?: string,
	score?: number,
	ratedBy?: string,
	createdAt?: Date
}

export interface IRouteHasPermission {
	route: string,
	dictPermissionId: string
}

export interface ISchedulers {
	id: string,
	name: string,
	description?: string,
	createdBy?: string,
	meetingTypeId: string,
	recurrenceRule: string,
	recurrenceStart?: Date,
	recurrenceEnd?: Date,
	startDateTime: Date,
	endDateTime: Date,
	createdDate: Date
}

export interface ISessionAudit {
	sessionId: string,
	tenantId: string,
	userRoleId: string,
	route?: string,
	requestDate: Date,
	request?: object
}

export interface ISocietyBankAccount {
	id: string,
	bankName: string,
	accountNumberEncrypted: string,
	ifscEncrypted: string,
	addedBy: string,
	updatedBy: string,
	createdAt: Date,
	updatedAt: Date
}

export interface ISpatialRefSys {
	srid: number,
	authName?: string,
	authSrid?: number,
	srtext?: string,
	proj4text?: string
}

export interface ISubscriptions {
	id: string,
	displayName: string,
	description: string,
	subscriptionCategory: string,
	subscriptionType: string,
	amount: string,
	active: boolean,
	validStart: Date,
	validEnd?: Date,
	createdDate: Date
}

export interface ITaskAssignment {
	id: string,
	taskId: string,
	userId: string,
	startDate: Date,
	endDate?: Date,
	dictWorkStatusId: string,
	approvedBy: string,
	blockId: string,
	active?: boolean,
	createdAt: Date
}

export interface ITaskTracking {
	id: string,
	taskAssignmentId: string,
	userId: string,
	startDate: Date,
	endDate?: Date,
	dictWorkStatusId: string,
	dictWorkApprovalStatusId?: string,
	approvedBy: string,
	blockId: string,
	active?: boolean,
	createdAt: Date
}

export interface ITransaction {
	id: string,
	billingId: string,
	description: string,
	received: string,
	status: string,
	orderId?: string,
	paymentId?: string,
	paySignature?: string,
	payoutId?: string,
	dateTime: Date
}

export interface IUserRole {
	id: string,
	username: string,
	dictPermissionGroupId?: string,
	personId: string
}

export interface IUserRoleResetToken {
	id: string,
	userRoleId: string,
	expires: Date,
	valid: boolean
}

export interface IUserRoleSession {
	id: string,
	tenantId: string,
	userRoleId: string,
	sessionToken: string,
	refreshToken: string,
	sessionExpires: Date,
	refreshExpires: Date,
	valid?: boolean
}

export interface IUserTask {
	id: string,
	typeOfWork: string,
	displayName: string,
	description: string,
	dictWorkDuration: string,
	blockId: string,
	active?: boolean,
	createdAt: Date
}

export interface IWaterReadings {
	id: string,
	houseId: string,
	month: number,
	year: number,
	reading: string,
	overrideReading?: string,
	costPerMl?: string,
	updatedAt: Date,
	createAt: Date
}

export interface IWaterReadingsSettings {
	id: string,
	blockId: string,
	houseId?: string,
	month: number,
	year: number,
	costPerMl: string,
	updatedAt: Date,
	createdAt: Date
}

export interface IGeographyColumns {
	fTableCatalog?: string,
	fTableSchema?: string,
	fTableName?: string,
	fGeographyColumn?: string,
	coordDimension?: number,
	srid?: number,
	type?: string
}

export interface IGeometryColumns {
	fTableCatalog?: string,
	fTableSchema?: string,
	fTableName?: string,
	fGeometryColumn?: string,
	coordDimension?: number,
	srid?: number,
	type?: string
}

export interface IVBilling {
	id?: string,
	description?: string,
	houseId?: string,
	totalBill?: string,
	year?: number,
	month?: number,
	dateTime?: Date,
	rn?: string
}

export interface IVBlockHasSubscriptions {
	id?: string,
	displayName?: string,
	description?: string,
	subscriptionCategory?: string,
	subscriptionType?: string,
	amount?: string,
	active?: boolean,
	validStart?: Date,
	validEnd?: Date,
	createdDate?: Date,
	dictSubscriptionCategoryTypeCode?: string,
	dictSubscriptionCategoryTypeDescription?: string,
	dictSubscriptionCategoryTypeDisplayName?: string,
	dictSubscriptionTypeCode?: string,
	dictSubscriptionTypeDescription?: string,
	dictSubscriptionTypeDisplayName?: string,
	startMonth?: number,
	startYear?: number,
	endMonth?: number,
	endYear?: number,
	blockId?: string
}

export interface IVExpenses {
	id?: string,
	description?: string,
	expensesCategory?: string,
	expensesType?: string,
	appliesTo?: string,
	blockId?: string,
	houseId?: string,
	amount?: string,
	active?: boolean,
	spendDate?: Date,
	createdDate?: Date,
	dictExpensesCategoryTypeCode?: string,
	dictExpensesCategoryTypeDescription?: string,
	dictExpensesCategoryTypeDisplayName?: string,
	dictExpensesTypeCode?: string,
	dictExpensesTypeDescription?: string,
	dictExpensesTypeDisplayName?: string,
	appliesToCode?: string,
	appliesToDescription?: string,
	appliesToDisplayName?: string,
	houseNumber?: number,
	blockName?: string,
	month?: number,
	year?: number
}

export interface IVHouse {
	id?: string,
	name?: string,
	number?: number,
	houseGroup?: string,
	floor?: string,
	area?: string,
	areaUnits?: string,
	blockId?: string,
	occupiedBy?: string,
	ownerId?: string,
	active?: boolean,
	createdDate?: Date,
	dictHouseStatusId?: string,
	floorNumber?: number,
	dictAreaUnitsDisplayName?: string,
	blockName?: string,
	occupiedByUser?: string,
	ownerUser?: string,
	dictHouseStatusDisplayName?: string,
	dictHouseStatusDescription?: string,
	dictHouseStatusCode?: string
}

export interface IVHouseHasSubscriptions {
	id?: string,
	displayName?: string,
	description?: string,
	subscriptionCategory?: string,
	subscriptionType?: string,
	amount?: string,
	active?: boolean,
	validStart?: Date,
	validEnd?: Date,
	createdDate?: Date,
	dictSubscriptionCategoryTypeCode?: string,
	dictSubscriptionCategoryTypeDescription?: string,
	dictSubscriptionCategoryTypeDisplayName?: string,
	dictSubscriptionTypeCode?: string,
	dictSubscriptionTypeDescription?: string,
	dictSubscriptionTypeDisplayName?: string,
	startMonth?: number,
	startYear?: number,
	endMonth?: number,
	endYear?: number,
	houseId?: string,
	houseNumber?: number
}

export interface IVHouseMaintenance {
	id?: string,
	blockId?: string,
	houseId?: string,
	month?: number,
	year?: number,
	dictAreaUnitId?: string,
	hMAreaUnitsDisplayName?: string,
	areaUnits?: string,
	dictAreaUnitsDisplayName?: string,
	area?: string,
	cost?: string,
	createdAt?: Date,
	updatedAt?: Date,
	totalCost?: number
}

export interface IVLastBilling {
	id?: string,
	description?: string,
	houseId?: string,
	totalBill?: string,
	year?: number,
	month?: number,
	dateTime?: Date,
	rn?: string,
	remainingPayment?: string,
	totalReceivedPayment?: string,
	lastReceivedPayment?: string
}

export interface IVMonthlySubscriptions {
	houseId?: string,
	monthlySum?: string
}

export interface IVSchedulers {
	meetingId?: string,
	meetingName?: string,
	meetingDescription?: string,
	meetingStart?: Date,
	meetingEnd?: Date,
	recurrenceStart?: Date,
	recurrenceEnd?: Date,
	recurrenceRule?: string,
	meetingType?: string,
	meetingTypeId?: string,
	participants?: string
}

export interface IVSubscriptions {
	id?: string,
	displayName?: string,
	description?: string,
	subscriptionCategory?: string,
	subscriptionType?: string,
	amount?: string,
	active?: boolean,
	validStart?: Date,
	validEnd?: Date,
	createdDate?: Date,
	dictSubscriptionCategoryTypeCode?: string,
	dictSubscriptionCategoryTypeDescription?: string,
	dictSubscriptionCategoryTypeDisplayName?: string,
	dictSubscriptionTypeCode?: string,
	dictSubscriptionTypeDescription?: string,
	dictSubscriptionTypeDisplayName?: string,
	startMonth?: number,
	startYear?: number,
	endMonth?: number,
	endYear?: number
}

export interface IVUserRolePermissions {
	userRoleId?: string,
	permissionGroupId?: string,
	permissionGroupCode?: string,
	permissionGroupDisplayName?: string,
	permissionId?: string,
	permissionCode?: string,
	permissionDisplayName?: string
}

export interface IVUserTasks {
	id?: string,
	taskId?: string,
	userId?: string,
	startDate?: Date,
	endDate?: Date,
	dictWorkStatusId?: string,
	dictWorkStatusDisplayName?: string,
	dictWorkStatusDescription?: string,
	approvedBy?: string,
	active?: boolean,
	createdAt?: Date,
	displayName?: string,
	description?: string,
	workTypeId?: string,
	workTypeDisplayName?: string,
	workTypeDescription?: string,
	workDurationId?: string,
	workDurationDisplayName?: string,
	workDurationDescription?: string,
	assignedUserId?: string,
	assignedUser?: string,
	approverUserId?: string,
	approverUser?: string,
	workApprovalStatusId?: string,
	workApprovalStatusDisplayName?: string,
	workApprovalStatusDescription?: string,
	taskTrackingId?: string,
	blockId?: string
}

export interface IVWaterReadings {
	id?: string,
	number?: number,
	houseId?: string,
	blockId?: string,
	costPerMl?: string,
	globalCostPerMl?: string,
	month?: number,
	year?: number,
	createAt?: Date,
	updatedAt?: Date,
	isOverride?: boolean,
	reading?: string,
	previousReading?: string,
	consumption?: string,
	waterBill?: string
}

export interface IMaintenancePdf {
	id: string,
	societyId: string,
	htmlContent?: string,
	parameters?: object,
	sqlQuery: string,
	pdfTypeId: string,
	createdDate: Date
}

export interface IPasswordResetTokens {
	id: string,
	username: string,
	token: string,
	createdAt: Date,
	expiresAt: Date,
	used: boolean
}

export interface IPerson {
	id: string,
	title?: string,
	firstName?: string,
	lastName?: string,
	middleName?: string,
	dateOfBirth?: Date,
	credentials?: string,
	dictGenderId?: string,
	suffix?: string,
	dictEducationLevelId?: string,
	personImage?: string,
	dictEthnicityId?: string,
	dictRaceId?: string,
	dictMaritalStatusId?: string
}

export interface IPersonHasContactAddress {
	personId: string,
	contactAddressId: string,
	startDate: Date,
	endDate?: Date
}

export interface IPersonHasContactEmail {
	personId: string,
	contactEmailId: string,
	startDate: Date,
	endDate?: Date
}

export interface IPersonHasContactPhone {
	personId: string,
	contactPhoneId: string,
	startDate: Date,
	endDate?: Date
}

export interface ISociety {
	id: string,
	title: string,
	dateOfRegistration: Date,
	active: boolean
}

export interface ISocietyHasContactAddress {
	societyId: string,
	contactAddressId: string,
	startDate: Date,
	endDate?: Date
}

export interface ISocietyHasContactEmail {
	societyId: string,
	contactEmailId: string,
	startDate: Date,
	endDate?: Date
}

export interface ISocietyHasContactPhone {
	societyId: string,
	contactPhoneId: string,
	startDate: Date,
	endDate?: Date
}

export interface ISocietyHasUsers {
	societyId: string,
	userRoleId: string,
	createdDate: Date
}

export interface ITenant {
	id: string,
	code: string,
	entryName?: string,
	displayName?: string,
	contactAddressId?: string
}

export interface IUserLoginTokenSession {
	id: string,
	societyId: string,
	contactEmailId: string,
	contactPhoneId: string,
	dictPermissionGroupId: string,
	sessionToken: string,
	sessionExpires: Date,
	isRegistered?: boolean,
	valid?: boolean
}

export interface IUsers {
	id: string,
	personId: string,
	username: string,
	active?: boolean,
	hash?: string,
	secure?: string,
	locked: boolean
}

export interface IVSociety {
	id?: string,
	title?: string,
	dateOfRegistration?: Date,
	active?: boolean,
	contactAddresId?: string,
	street1?: string,
	street2?: string,
	city?: string,
	zipCode?: string,
	dictAddressTypeId?: string,
	dictAddressTypeCode?: string,
	dictAddressTypeDescription?: string,
	dictAddressTypeDisplayName?: string,
	stateId?: string,
	stateCode?: string,
	stateDisplayName?: string,
	countryId?: string,
	countryCode?: string,
	countryDisplayName?: string,
	phoneId?: string,
	phone?: string,
	dictPhoneTypeId?: string,
	dictPhoneTypeCode?: string,
	dictPhoneTypeDescription?: string,
	dictPhoneTypeDisplayName?: string,
	emailId?: string,
	email?: string,
	dictEmailTypeId?: string,
	dictEmailTypeCode?: string,
	dictEmailTypeDescription?: string,
	dictEmailTypeDisplayName?: string
}

export interface IVSocietyHasContactAddress {
	societyId?: string,
	contactAddresId?: string,
	street1?: string,
	street2?: string,
	city?: string,
	zipCode?: string,
	isPrimary?: boolean,
	dictAddressTypeId?: string,
	dictAddressTypeCode?: string,
	dictAddressTypeDescription?: string,
	dictAddressTypeDisplayName?: string,
	stateId?: string,
	stateCode?: string,
	stateDisplayName?: string,
	countryId?: string,
	countryCode?: string,
	countryDisplayName?: string
}

export interface IVSocietyHasContactEmail {
	societyId?: string,
	emailId?: string,
	email?: string,
	isPrimary?: boolean,
	dictEmailTypeId?: string,
	dictEmailTypeCode?: string,
	dictEmailTypeDescription?: string,
	dictEmailTypeDisplayName?: string
}

export interface IVSocietyHasContactPhone {
	societyId?: string,
	phoneId?: string,
	phone?: string,
	isPrimary?: boolean,
	dictPhoneTypeId?: string,
	dictPhoneTypeCode?: string,
	dictPhoneTypeDescription?: string,
	dictPhoneTypeDisplayName?: string
}

export interface IVUser {
	userRoleId?: string,
	personId?: string,
	username?: string,
	email?: string,
	phone?: string,
	active?: boolean,
	title?: string,
	firstName?: string,
	middleName?: string,
	lastName?: string,
	suffix?: string,
	credentials?: string,
	dictGenderId?: string,
	genderDescription?: string,
	genderDisplayName?: string,
	genderCode?: string,
	dictEducationLevelId?: string,
	educationLevelDescription?: string,
	educationLevelDisplayName?: string,
	educationLevelCode?: string,
	dictEthnicityId?: string,
	ethnicityDisplayName?: string,
	ethnicityDescription?: string,
	ethnicityCode?: string,
	dictRaceId?: string,
	raceDisplayName?: string,
	raceDescription?: string,
	raceCode?: string,
	dictMaritalStatusId?: string,
	maritalStatusDisplayName?: string,
	maritalStatusDescription?: string,
	maritalStatusCode?: string,
	dateOfBirth?: Date,
	street1?: string,
	street2?: string,
	city?: string,
	dictStateId?: string,
	dictStateCode?: string,
	dictStateDisplayName?: string,
	zipCode?: string,
	dictCountryId?: string,
	dictCountryCode?: string,
	dictCountryDisplayName?: string,
	locked?: boolean
}

export interface IVUserRoleHasContactAddress {
	userRoleId?: string,
	personId?: string,
	contactAddresId?: string,
	street1?: string,
	street2?: string,
	city?: string,
	zipCode?: string,
	isPrimary?: boolean,
	dictAddressTypeId?: string,
	dictAddressTypeCode?: string,
	dictAddressTypeDescription?: string,
	dictAddressTypeDisplayName?: string,
	stateId?: string,
	stateCode?: string,
	stateDisplayName?: string,
	countryId?: string,
	countryCode?: string,
	countryDisplayName?: string
}

export interface IVUserRoleHasContactEmail {
	userRoleId?: string,
	personId?: string,
	emailId?: string,
	email?: string,
	isPrimary?: boolean,
	dictEmailTypeId?: string,
	dictEmailTypeCode?: string,
	dictEmailTypeDescription?: string,
	dictEmailTypeDisplayName?: string
}

export interface IVUserRoleHasContactPhone {
	userRoleId?: string,
	personId?: string,
	phoneId?: string,
	phone?: string,
	isPrimary?: boolean,
	dictPhoneTypeId?: string,
	dictPhoneTypeCode?: string,
	dictPhoneTypeDescription?: string,
	dictPhoneTypeDisplayName?: string
}
