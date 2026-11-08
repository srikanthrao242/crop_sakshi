package com.cropsakshi.api.util

import java.util.UUID

object Constants {

  val WM_ADDRESS       = "WM_ADDRESS"
  val WM_CONTACT_PHONE = "WM_CONTACT_PHONE"
  val WM_CONTACT_EMAIL = "WM_CONTACT_EMAIL"
  val WM_WORK_EMAIL    = "WM_WORK_EMAIL"
  val WM_WORK_PHONE    = "WM_WORK_PHONE"
  val WM_WORK_ADDRESS  = "WM_WORK_ADDRESS"
  val WM_DOC_PENDING   = "WM_DOC_PENDING"
  val WM_DOC_COMPLETED = "WM_DOC_COMPLETED"
  val WM_DOC_ERROR     = "WM_DOC_ERROR"

  val OCCUPIED_BY_OWNER_FOR_RENT = "OCCUPIED_BY_OWNER_FOR_RENT"
  val VACANT_FOR_RENT            = "VACANT_FOR_RENT"
  val OCCUPIED_BY_OWNER_FOR_SALE = "OCCUPIED_BY_OWNER_FOR_SALE"
  val VACANT_FOR_SALE            = "VACANT_FOR_SALE"

  // other contants
  val WM_SOCIETY_ADMIN = "WM_SOCIETY_ADMIN"

  val MASTER_DB = "sms-master"
  val DEV_DB    = "sms-dev"

  val MASTER_DB_ID                 = UUID.fromString("52bbd98e-e03b-40a6-ba1a-0d44ca0f0597")
  val ORG_PARTICIPANT_ROLE_ID      = UUID.fromString("01346dbb-68a3-4440-9734-bb059e545394")
  val ATTENDEE_PARTICIPANT_ROLE_ID = UUID.fromString("046b79e3-d345-49d7-afb5-840983eb8908")
  val PARTICIPANT_JOIN_STATUS      = UUID.fromString("262f83b2-5fa1-42aa-935a-a249c9547f7a")
  val PARKING_OCCUPIED_BY_OWNER    = UUID.fromString("23797bd7-3245-4650-a044-a7e925a4a571")

  object DictionaryTypes {

    object IDS {
      var PERMISSION                 = UUID.fromString("3f63e24d-751a-4630-903d-2b6fad4ef21e")
      var PERMISSION_GROUP           = UUID.fromString("00eaf194-702b-45f7-adb5-a3932103097f")
      var SYS_ADMIN_PERMISSION_GROUP = UUID.fromString("41af2599-c974-4288-9743-62df7c90f52c")
    }
  }

}
