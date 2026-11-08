
export interface IUserData {
  userRoleId: string;
  personId: string;
  username: string;
  dictPermissionGroup?: string;
  locked: boolean;
  title?: string;
  firstName?: string;
  lastName?: string;
  middleName?: string;
  dateOfBirth?: Date;
  credentials?: string;
  dictGenderId?: string;
  suffix?: string;
  dictEducationLevelId?: string;
  personImage?: string;
  dictEthnicityId?: string;
  dictRaceId?: string;
  dictMaritalStatusId?: string;
  contactAddress: IUserContactsAddress[];
  contactEmail: IUserContactEmail[];
  contactPhone: IUserContactPhone[];
}
export interface IUserContactsAddress {
  userRoleId?: string;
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
export interface IUserContactEmail {
  userRoleId?: string;
  emailId?: string;
  email?: string;
  isPrimary?: boolean;
  dictEmailTypeId?: string;
  dictEmailTypeCode?: string;
  dictEmailTypeDescription?: string;
  dictEmailTypeDisplayName?: string;
}
export interface IUserContactPhone {
  userRoleId?: string;
  phoneId?: string;
  phone?: string;
  isPrimary?: boolean;
  dictPhoneTypeId?: string;
  dictPhoneTypeCode?: string;
  dictPhoneTypeDescription?: string;
  dictPhoneTypeDisplayName?: string;
}