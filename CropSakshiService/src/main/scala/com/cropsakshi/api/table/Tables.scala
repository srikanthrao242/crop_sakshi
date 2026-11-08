package com.cropsakshi.api.table

import com.cropsakshi.api.util.QueryExtender

// AUTO-GENERATED Slick data model
/** Stand-alone Slick data model for immediate use */
object Tables
    extends {
      val profile = com.cropsakshi.api.services.persistence.MyPostgresDriver
    }
    with Tables

/**
 * Slick data model trait for extension, choice of backend or usage in the cake pattern. (Make sure
 * to initialize this late.)
 */
trait Tables {
  val profile: com.cropsakshi.api.services.persistence.MyPostgresDriver
  import profile.api._
  import slick.model.ForeignKeyAction
  import slick.collection.heterogeneous._
  import slick.collection.heterogeneous.syntax._
  // NOTE: GetResult mappers for plain SQL are only generated for
  // tables where Slick knows how to map the types of all columns.
  import slick.jdbc.{ GetResult => GR }

  /** DDL for all tables. Call .create to execute. */
  lazy val schema: profile.SchemaDescription = Array(
    AccountHolderDetails.schema,
    Billing.schema,
    BillingStatus.schema,
    BlockHasParking.schema,
    BlockHasSubscriptions.schema,
    Blocks.schema,
    ChatAttachments.schema,
    ChatGroupMembers.schema,
    ChatGroups.schema,
    ChatMessages.schema,
    Configuration.schema,
    ContactAddress.schema,
    ContactEmail.schema,
    ContactPhone.schema,
    DictAddressType.schema,
    DictAppliesToTypes.schema,
    DictAreaUnits.schema,
    DictCountries.schema,
    DictDocumentStatusType.schema,
    DictEducationLevel.schema,
    DictEmailType.schema,
    DictEthnicity.schema,
    DictExpensesCategoryTypes.schema,
    DictExpensesTypes.schema,
    DictGender.schema,
    DictHouseGroupTypes.schema,
    DictHouseStatus.schema,
    Dictionary.schema,
    DictionaryType.schema,
    DictMaritalStatus.schema,
    DictMeetingParticipantRole.schema,
    DictMeetingType.schema,
    DictParkingStatus.schema,
    DictParkingTypes.schema,
    DictParticipantJoinStatus.schema,
    DictPdfTypes.schema,
    DictPermission.schema,
    DictPermissionGroup.schema,
    DictPhoneType.schema,
    DictRace.schema,
    DictStates.schema,
    DictWorkApprovalStatus.schema,
    DictWorkDuration.schema,
    DictWorkStatus.schema,
    DictWorkTypes.schema,
    EventNotification.schema,
    Expenses.schema,
    FileChunks.schema,
    FilePermissions.schema,
    Files.schema,
    FloorHasSubscriptions.schema,
    Floors.schema,
    FlywaySchemaHistory.schema,
    GeoFence.schema,
    GeographyColumns.schema,
    GeometryColumns.schema,
    House.schema,
    HouseHasSubscriptions.schema,
    HouseMaintenanceSettings.schema,
    HouseOwnershipHistory.schema,
    HouseRentalDetails.schema,
    HouseSalesDetails.schema,
    Invoices.schema,
    MaintenancePdf.schema,
    Notifications.schema,
    Parking.schema,
    Participants.schema,
    PasswordResetTokens.schema,
    PermissionGroupHasPermission.schema,
    Person.schema,
    PersonHasContactAddress.schema,
    PersonHasContactEmail.schema,
    PersonHasContactPhone.schema,
    Proposals.schema,
    ProposalsComments.schema,
    ProposalsRatings.schema,
    RouteHasPermission.schema,
    Schedulers.schema,
    SessionAudit.schema,
    Society.schema,
    SocietyBankAccount.schema,
    SocietyHasContactAddress.schema,
    SocietyHasContactEmail.schema,
    SocietyHasContactPhone.schema,
    SocietyHasUsers.schema,
    SpatialRefSys.schema,
    Subscriptions.schema,
    TaskAssignment.schema,
    TaskTracking.schema,
    Tenant.schema,
    Transaction.schema,
    UserLoginTokenSession.schema,
    UserRole.schema,
    UserRoleResetToken.schema,
    UserRoleSession.schema,
    Users.schema,
    UserTask.schema,
    VBilling.schema,
    VBlockHasSubscriptions.schema,
    VExpenses.schema,
    VHouse.schema,
    VHouseHasSubscriptions.schema,
    VHouseMaintenance.schema,
    VLastBilling.schema,
    VMonthlySubscriptions.schema,
    VSchedulers.schema,
    VSociety.schema,
    VSocietyHasContactAddress.schema,
    VSocietyHasContactEmail.schema,
    VSocietyHasContactPhone.schema,
    VSubscriptions.schema,
    VUser.schema,
    VUserRoleHasContactAddress.schema,
    VUserRoleHasContactEmail.schema,
    VUserRoleHasContactPhone.schema,
    VUserRolePermissions.schema,
    VUserTasks.schema,
    VWaterReadings.schema,
    WaterReadings.schema,
    WaterReadingsSettings.schema,
  ).reduceLeft(_ ++ _)

  /**
   * Entity class storing rows of table AccountHolderDetails
   * @param id
   *   Database column id SqlType(uuid)
   * @param name
   *   Database column name SqlType(varchar)
   * @param contact
   *   Database column contact SqlType(varchar)
   * @param `type`
   *   Database column type SqlType(varchar)
   * @param accountType
   *   Database column account_type SqlType(varchar)
   * @param referenceId
   *   Database column reference_id SqlType(varchar)
   * @param razorContactId
   *   Database column razor_contact_id SqlType(varchar)
   * @param fundAccountId
   *   Database column fund_account_id SqlType(varchar)
   * @param notes
   *   Database column notes SqlType(jsonb), Default(None)
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class AccountHolderDetailsRow(
    id: java.util.UUID,
    name: String,
    contact: String,
    `type`: String,
    accountType: String,
    referenceId: String,
    razorContactId: String,
    fundAccountId: String,
    notes: Option[io.circe.Json] = None,
    createdAt: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching AccountHolderDetailsRow objects using plain SQL queries */
  implicit def GetResultAccountHolderDetailsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[io.circe.Json]],
    e3: GR[java.sql.Timestamp],
  ): GR[AccountHolderDetailsRow] = GR {
    prs =>
      import prs._
      (AccountHolderDetailsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[String],
        <<[String],
        <<[String],
        <<[String],
        <<?[io.circe.Json],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table account_holder_details. Objects of this class serve as prototypes
   * for rows in queries. NOTE: The following names collided with Scala keywords and were escaped:
   * type
   */
  class AccountHolderDetails(_tableTag: Tag)
      extends profile.api.Table[AccountHolderDetailsRow](_tableTag, "account_holder_details") {

    def * = (
      (
        id,
        name,
        contact,
        `type`,
        accountType,
        referenceId,
        razorContactId,
        fundAccountId,
        notes,
        createdAt,
      ),
    ).mapTo[AccountHolderDetailsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(name),
        Rep.Some(contact),
        Rep.Some(`type`),
        Rep.Some(accountType),
        Rep.Some(referenceId),
        Rep.Some(razorContactId),
        Rep.Some(fundAccountId),
        notes,
        Rep.Some(createdAt),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (AccountHolderDetailsRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
            _8.get,
            _9,
            _10.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid) */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id")

    /** Database column name SqlType(varchar) */
    val name: Rep[String] = column[String]("name")

    /** Database column contact SqlType(varchar) */
    val contact: Rep[String] = column[String]("contact")

    /**
     * Database column type SqlType(varchar) NOTE: The name was escaped because it collided with a
     * Scala keyword.
     */
    val `type`: Rep[String] = column[String]("type")

    /** Database column account_type SqlType(varchar) */
    val accountType: Rep[String] = column[String]("account_type")

    /** Database column reference_id SqlType(varchar) */
    val referenceId: Rep[String] = column[String]("reference_id")

    /** Database column razor_contact_id SqlType(varchar) */
    val razorContactId: Rep[String] = column[String]("razor_contact_id")

    /** Database column fund_account_id SqlType(varchar) */
    val fundAccountId: Rep[String] = column[String]("fund_account_id")

    /** Database column notes SqlType(jsonb), Default(None) */
    val notes: Rep[Option[io.circe.Json]] = column[Option[io.circe.Json]]("notes", O.Default(None))

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
  }

  /** Collection-like TableQuery object for table AccountHolderDetails */
  lazy val AccountHolderDetails = new TableQuery(tag => new AccountHolderDetails(tag))

  /**
   * Entity class storing rows of table Billing
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param description
   *   Database column description SqlType(varchar)
   * @param houseId
   *   Database column house_id SqlType(uuid)
   * @param totalBill
   *   Database column total_bill SqlType(numeric)
   * @param year
   *   Database column year SqlType(int4)
   * @param month
   *   Database column month SqlType(int4)
   * @param dateTime
   *   Database column date_time SqlType(timestamp)
   */
  case class BillingRow(
    id: java.util.UUID,
    description: String,
    houseId: java.util.UUID,
    totalBill: scala.math.BigDecimal,
    year: Int,
    month: Int,
    dateTime: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching BillingRow objects using plain SQL queries */
  implicit def GetResultBillingRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[scala.math.BigDecimal],
    e3: GR[Int],
    e4: GR[java.sql.Timestamp],
  ): GR[BillingRow] = GR {
    prs =>
      import prs._
      (BillingRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[java.util.UUID],
        <<[scala.math.BigDecimal],
        <<[Int],
        <<[Int],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table billing. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Billing(_tableTag: Tag) extends profile.api.Table[BillingRow](_tableTag, "billing") {
    def * = ((id, description, houseId, totalBill, year, month, dateTime)).mapTo[BillingRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(description),
        Rep.Some(houseId),
        Rep.Some(totalBill),
        Rep.Some(year),
        Rep.Some(month),
        Rep.Some(dateTime),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (BillingRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7.get)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column house_id SqlType(uuid) */
    val houseId: Rep[java.util.UUID] = column[java.util.UUID]("house_id")

    /** Database column total_bill SqlType(numeric) */
    val totalBill: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("total_bill")

    /** Database column year SqlType(int4) */
    val year: Rep[Int] = column[Int]("year")

    /** Database column month SqlType(int4) */
    val month: Rep[Int] = column[Int]("month")

    /** Database column date_time SqlType(timestamp) */
    val dateTime: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("date_time")

    /** Foreign key referencing House (database name billing_house_id_fkey) */
    lazy val houseFk = foreignKey("billing_house_id_fkey", houseId, House)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Billing */
  lazy val Billing = new TableQuery(tag => new Billing(tag))

  /**
   * Entity class storing rows of table BillingStatus
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param billingId
   *   Database column billing_id SqlType(uuid)
   * @param description
   *   Database column description SqlType(varchar)
   * @param remainingPayment
   *   Database column remaining_payment SqlType(numeric)
   * @param totalReceivedPayment
   *   Database column total_received_payment SqlType(numeric)
   * @param lastReceivedPayment
   *   Database column last_received_payment SqlType(numeric)
   * @param updatedDateTime
   *   Database column updated_date_time SqlType(timestamp)
   */
  case class BillingStatusRow(
    id: java.util.UUID,
    billingId: java.util.UUID,
    description: String,
    remainingPayment: scala.math.BigDecimal,
    totalReceivedPayment: scala.math.BigDecimal,
    lastReceivedPayment: scala.math.BigDecimal,
    updatedDateTime: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching BillingStatusRow objects using plain SQL queries */
  implicit def GetResultBillingStatusRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[scala.math.BigDecimal],
    e3: GR[java.sql.Timestamp],
  ): GR[BillingStatusRow] = GR {
    prs =>
      import prs._
      (BillingStatusRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
        <<[scala.math.BigDecimal],
        <<[scala.math.BigDecimal],
        <<[scala.math.BigDecimal],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table billing_status. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class BillingStatus(_tableTag: Tag)
      extends profile.api.Table[BillingStatusRow](_tableTag, "billing_status") {

    def * = (
      (
        id,
        billingId,
        description,
        remainingPayment,
        totalReceivedPayment,
        lastReceivedPayment,
        updatedDateTime,
      ),
    ).mapTo[BillingStatusRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(billingId),
        Rep.Some(description),
        Rep.Some(remainingPayment),
        Rep.Some(totalReceivedPayment),
        Rep.Some(lastReceivedPayment),
        Rep.Some(updatedDateTime),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (BillingStatusRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column billing_id SqlType(uuid) */
    val billingId: Rep[java.util.UUID] = column[java.util.UUID]("billing_id")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column remaining_payment SqlType(numeric) */
    val remainingPayment: Rep[scala.math.BigDecimal] =
      column[scala.math.BigDecimal]("remaining_payment")

    /** Database column total_received_payment SqlType(numeric) */
    val totalReceivedPayment: Rep[scala.math.BigDecimal] =
      column[scala.math.BigDecimal]("total_received_payment")

    /** Database column last_received_payment SqlType(numeric) */
    val lastReceivedPayment: Rep[scala.math.BigDecimal] =
      column[scala.math.BigDecimal]("last_received_payment")

    /** Database column updated_date_time SqlType(timestamp) */
    val updatedDateTime: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_date_time")

    /** Foreign key referencing Billing (database name billing_status_billing_id_fkey) */
    lazy val billingFk = foreignKey("billing_status_billing_id_fkey", billingId, Billing)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table BillingStatus */
  lazy val BillingStatus = new TableQuery(tag => new BillingStatus(tag))

  /**
   * Entity class storing rows of table BlockHasParking
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param parkingType
   *   Database column parking_type SqlType(uuid)
   * @param numberOfParking
   *   Database column number_of_parking SqlType(int4), Default(0)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param updatedDate
   *   Database column updated_date SqlType(timestamp)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   * @param blockId
   *   Database column block_id SqlType(uuid)
   */
  case class BlockHasParkingRow(
    id: java.util.UUID,
    parkingType: java.util.UUID,
    numberOfParking: Int = 0,
    active: Boolean = true,
    updatedDate: java.sql.Timestamp,
    createdDate: java.sql.Timestamp,
    blockId: java.util.UUID,
  )

  /** GetResult implicit for fetching BlockHasParkingRow objects using plain SQL queries */
  implicit def GetResultBlockHasParkingRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Int],
    e2: GR[Boolean],
    e3: GR[java.sql.Timestamp],
  ): GR[BlockHasParkingRow] = GR {
    prs =>
      import prs._
      (BlockHasParkingRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[Int],
        <<[Boolean],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
        <<[java.util.UUID],
      ))
  }

  /**
   * Table description of table block_has_parking. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class BlockHasParking(_tableTag: Tag)
      extends profile.api.Table[BlockHasParkingRow](_tableTag, "block_has_parking") {

    def * = ((id, parkingType, numberOfParking, active, updatedDate, createdDate, blockId)).mapTo[
      BlockHasParkingRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(parkingType),
        Rep.Some(numberOfParking),
        Rep.Some(active),
        Rep.Some(updatedDate),
        Rep.Some(createdDate),
        Rep.Some(blockId),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (BlockHasParkingRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column parking_type SqlType(uuid) */
    val parkingType: Rep[java.util.UUID] = column[java.util.UUID]("parking_type")

    /** Database column number_of_parking SqlType(int4), Default(0) */
    val numberOfParking: Rep[Int] = column[Int]("number_of_parking", O.Default(0))

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column updated_date SqlType(timestamp) */
    val updatedDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_date")

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Database column block_id SqlType(uuid) */
    val blockId: Rep[java.util.UUID] = column[java.util.UUID]("block_id")

    /**
     * Foreign key referencing DictParkingTypes (database name block_has_parking_parking_type_fkey)
     */
    lazy val dictParkingTypesFk = foreignKey(
      "block_has_parking_parking_type_fkey",
      parkingType,
      DictParkingTypes,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table BlockHasParking */
  lazy val BlockHasParking = new TableQuery(tag => new BlockHasParking(tag))

  /**
   * Entity class storing rows of table BlockHasSubscriptions
   * @param subscriptionsId
   *   Database column subscriptions_id SqlType(uuid)
   * @param blockId
   *   Database column block_id SqlType(uuid)
   * @param distribute
   *   Database column distribute SqlType(bool), Default(false)
   */
  case class BlockHasSubscriptionsRow(
    subscriptionsId: java.util.UUID,
    blockId: java.util.UUID,
    distribute: Boolean = false,
  )

  /** GetResult implicit for fetching BlockHasSubscriptionsRow objects using plain SQL queries */
  implicit def GetResultBlockHasSubscriptionsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Boolean],
  ): GR[BlockHasSubscriptionsRow] = GR {
    prs =>
      import prs._
      (BlockHasSubscriptionsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table block_has_subscriptions. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class BlockHasSubscriptions(_tableTag: Tag)
      extends profile.api.Table[BlockHasSubscriptionsRow](_tableTag, "block_has_subscriptions") {
    def * = ((subscriptionsId, blockId, distribute)).mapTo[BlockHasSubscriptionsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(subscriptionsId), Rep.Some(blockId), Rep.Some(distribute))).shaped.<>(
      { r =>
        import r._; _1.map(_ => (BlockHasSubscriptionsRow.apply _).tupled((_1.get, _2.get, _3.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column subscriptions_id SqlType(uuid) */
    val subscriptionsId: Rep[java.util.UUID] = column[java.util.UUID]("subscriptions_id")

    /** Database column block_id SqlType(uuid) */
    val blockId: Rep[java.util.UUID] = column[java.util.UUID]("block_id")

    /** Database column distribute SqlType(bool), Default(false) */
    val distribute: Rep[Boolean] = column[Boolean]("distribute", O.Default(false))

    /** Primary key of BlockHasSubscriptions (database name pk_block_has_subscriptions) */
    val pk = primaryKey("pk_block_has_subscriptions", (subscriptionsId, blockId))

    /** Foreign key referencing Blocks (database name block_has_subscriptions_block_id_fkey) */
    lazy val blocksFk = foreignKey("block_has_subscriptions_block_id_fkey", blockId, Blocks)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /**
     * Foreign key referencing Subscriptions (database name
     * block_has_subscriptions_subscriptions_id_fkey)
     */
    lazy val subscriptionsFk = foreignKey(
      "block_has_subscriptions_subscriptions_id_fkey",
      subscriptionsId,
      Subscriptions,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table BlockHasSubscriptions */
  lazy val BlockHasSubscriptions = new TableQuery(tag => new BlockHasSubscriptions(tag))

  /**
   * Entity class storing rows of table Blocks
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param name
   *   Database column name SqlType(varchar)
   * @param numberOfHouses
   *   Database column number_of_houses SqlType(int4)
   * @param numberOfFloors
   *   Database column number_of_floors SqlType(int4), Default(None)
   * @param area
   *   Database column area SqlType(varchar), Default(None)
   * @param areaUnits
   *   Database column area_units SqlType(uuid), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(Some(true))
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   */
  case class BlocksRow(
    id: java.util.UUID,
    name: String,
    numberOfHouses: Int,
    numberOfFloors: Option[Int] = None,
    area: Option[String] = None,
    areaUnits: Option[java.util.UUID] = None,
    active: Option[Boolean] = Some(true),
    createdDate: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching BlocksRow objects using plain SQL queries */
  implicit def GetResultBlocksRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Int],
    e3: GR[Option[Int]],
    e4: GR[Option[String]],
    e5: GR[Option[java.util.UUID]],
    e6: GR[Option[Boolean]],
    e7: GR[java.sql.Timestamp],
  ): GR[BlocksRow] = GR {
    prs =>
      import prs._
      (BlocksRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[Int],
        <<?[Int],
        <<?[String],
        <<?[java.util.UUID],
        <<?[Boolean],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table blocks. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Blocks(_tableTag: Tag) extends profile.api.Table[BlocksRow](_tableTag, "blocks") {

    def * = (
      (
        id,
        name,
        numberOfHouses,
        numberOfFloors,
        area,
        areaUnits,
        active,
        createdDate,
      ),
    ).mapTo[BlocksRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(name),
        Rep.Some(numberOfHouses),
        numberOfFloors,
        area,
        areaUnits,
        active,
        Rep.Some(createdDate),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ => (BlocksRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5, _6, _7, _8.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column name SqlType(varchar) */
    val name: Rep[String] = column[String]("name")

    /** Database column number_of_houses SqlType(int4) */
    val numberOfHouses: Rep[Int] = column[Int]("number_of_houses")

    /** Database column number_of_floors SqlType(int4), Default(None) */
    val numberOfFloors: Rep[Option[Int]] = column[Option[Int]]("number_of_floors", O.Default(None))

    /** Database column area SqlType(varchar), Default(None) */
    val area: Rep[Option[String]] = column[Option[String]]("area", O.Default(None))

    /** Database column area_units SqlType(uuid), Default(None) */
    val areaUnits: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("area_units", O.Default(None))

    /** Database column active SqlType(bool), Default(Some(true)) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(Some(true)))

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Foreign key referencing DictAreaUnits (database name blocks_area_units_fkey) */
    lazy val dictAreaUnitsFk = foreignKey("blocks_area_units_fkey", areaUnits, DictAreaUnits)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Blocks */
  lazy val Blocks = new TableQuery(tag => new Blocks(tag))

  /**
   * Entity class storing rows of table ChatAttachments
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param messageId
   *   Database column message_id SqlType(uuid), Default(None)
   * @param fileContent
   *   Database column file_content SqlType(varchar), Default(None)
   * @param fileType
   *   Database column file_type SqlType(varchar), Length(50,true), Default(None)
   */
  case class ChatAttachmentsRow(
    id: java.util.UUID,
    messageId: Option[java.util.UUID] = None,
    fileContent: Option[String] = None,
    fileType: Option[String] = None,
  )

  /** GetResult implicit for fetching ChatAttachmentsRow objects using plain SQL queries */
  implicit def GetResultChatAttachmentsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.util.UUID]],
    e2: GR[Option[String]],
  ): GR[ChatAttachmentsRow] = GR {
    prs =>
      import prs._
      (ChatAttachmentsRow.apply _).tupled((
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
      ))
  }

  /**
   * Table description of table chat_attachments. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class ChatAttachments(_tableTag: Tag)
      extends profile.api.Table[ChatAttachmentsRow](_tableTag, "chat_attachments") {
    def * = ((id, messageId, fileContent, fileType)).mapTo[ChatAttachmentsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), messageId, fileContent, fileType)).shaped.<>(
      { r =>
        import r._; _1.map(_ => (ChatAttachmentsRow.apply _).tupled((_1.get, _2, _3, _4)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column message_id SqlType(uuid), Default(None) */
    val messageId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("message_id", O.Default(None))

    /** Database column file_content SqlType(varchar), Default(None) */
    val fileContent: Rep[Option[String]] = column[Option[String]]("file_content", O.Default(None))

    /** Database column file_type SqlType(varchar), Length(50,true), Default(None) */
    val fileType: Rep[Option[String]] =
      column[Option[String]]("file_type", O.Length(50, varying = true), O.Default(None))

    /** Foreign key referencing ChatMessages (database name chat_attachments_message_id_fkey) */
    lazy val chatMessagesFk =
      foreignKey("chat_attachments_message_id_fkey", messageId, ChatMessages)(
        r => Rep.Some(r.id),
        onUpdate = ForeignKeyAction.NoAction,
        onDelete = ForeignKeyAction.NoAction,
      )
  }

  /** Collection-like TableQuery object for table ChatAttachments */
  lazy val ChatAttachments = new TableQuery(tag => new ChatAttachments(tag))

  /**
   * Entity class storing rows of table ChatGroupMembers
   * @param groupId
   *   Database column group_id SqlType(uuid)
   * @param userId
   *   Database column user_id SqlType(uuid)
   */
  case class ChatGroupMembersRow(groupId: java.util.UUID, userId: java.util.UUID)

  /** GetResult implicit for fetching ChatGroupMembersRow objects using plain SQL queries */
  implicit def GetResultChatGroupMembersRow(implicit
    e0: GR[java.util.UUID],
  ): GR[ChatGroupMembersRow] = GR {
    prs =>
      import prs._
      (ChatGroupMembersRow.apply _).tupled((<<[java.util.UUID], <<[java.util.UUID]))
  }

  /**
   * Table description of table chat_group_members. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class ChatGroupMembers(_tableTag: Tag)
      extends profile.api.Table[ChatGroupMembersRow](_tableTag, "chat_group_members") {
    def * = ((groupId, userId)).mapTo[ChatGroupMembersRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(groupId), Rep.Some(userId))).shaped.<>(
      { r =>
        import r._; _1.map(_ => (ChatGroupMembersRow.apply _).tupled((_1.get, _2.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column group_id SqlType(uuid) */
    val groupId: Rep[java.util.UUID] = column[java.util.UUID]("group_id")

    /** Database column user_id SqlType(uuid) */
    val userId: Rep[java.util.UUID] = column[java.util.UUID]("user_id")

    /** Primary key of ChatGroupMembers (database name chat_group_members_pkey) */
    val pk = primaryKey("chat_group_members_pkey", (groupId, userId))

    /** Foreign key referencing ChatGroups (database name chat_group_members_group_id_fkey) */
    lazy val chatGroupsFk = foreignKey("chat_group_members_group_id_fkey", groupId, ChatGroups)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name chat_group_members_user_id_fkey) */
    lazy val userRoleFk = foreignKey("chat_group_members_user_id_fkey", userId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table ChatGroupMembers */
  lazy val ChatGroupMembers = new TableQuery(tag => new ChatGroupMembers(tag))

  /**
   * Entity class storing rows of table ChatGroups
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param name
   *   Database column name SqlType(varchar), Length(255,true)
   * @param createdBy
   *   Database column created_by SqlType(uuid), Default(None)
   */
  case class ChatGroupsRow(
    id: java.util.UUID,
    name: String,
    createdBy: Option[java.util.UUID] = None,
  )

  /** GetResult implicit for fetching ChatGroupsRow objects using plain SQL queries */
  implicit def GetResultChatGroupsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[java.util.UUID]],
  ): GR[ChatGroupsRow] = GR {
    prs =>
      import prs._
      (ChatGroupsRow.apply _).tupled((<<[java.util.UUID], <<[String], <<?[java.util.UUID]))
  }

  /**
   * Table description of table chat_groups. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class ChatGroups(_tableTag: Tag)
      extends profile.api.Table[ChatGroupsRow](_tableTag, "chat_groups") {
    def * = ((id, name, createdBy)).mapTo[ChatGroupsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(name), createdBy)).shaped.<>(
      { r =>
        import r._; _1.map(_ => (ChatGroupsRow.apply _).tupled((_1.get, _2.get, _3)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column name SqlType(varchar), Length(255,true) */
    val name: Rep[String] = column[String]("name", O.Length(255, varying = true))

    /** Database column created_by SqlType(uuid), Default(None) */
    val createdBy: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("created_by", O.Default(None))

    /** Foreign key referencing UserRole (database name chat_groups_created_by_fkey) */
    lazy val userRoleFk = foreignKey("chat_groups_created_by_fkey", createdBy, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table ChatGroups */
  lazy val ChatGroups = new TableQuery(tag => new ChatGroups(tag))

  /**
   * Entity class storing rows of table ChatMessages
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param senderId
   *   Database column sender_id SqlType(uuid), Default(None)
   * @param recipientId
   *   Database column recipient_id SqlType(uuid), Default(None)
   * @param groupId
   *   Database column group_id SqlType(uuid), Default(None)
   * @param replyToId
   *   Database column reply_to_id SqlType(uuid), Default(None)
   * @param content
   *   Database column content SqlType(text), Default(None)
   * @param contentType
   *   Database column content_type SqlType(varchar), Default(None)
   * @param timestamp
   *   Database column timestamp SqlType(timestamp)
   */
  case class ChatMessagesRow(
    id: java.util.UUID,
    senderId: Option[java.util.UUID] = None,
    recipientId: Option[java.util.UUID] = None,
    groupId: Option[java.util.UUID] = None,
    replyToId: Option[java.util.UUID] = None,
    content: Option[String] = None,
    contentType: Option[String] = None,
    timestamp: Option[java.sql.Timestamp],
  )

  /** GetResult implicit for fetching ChatMessagesRow objects using plain SQL queries */
  implicit def GetResultChatMessagesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.util.UUID]],
    e2: GR[Option[String]],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[ChatMessagesRow] = GR {
    prs =>
      import prs._
      (ChatMessagesRow.apply _).tupled((
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table chat_messages. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class ChatMessages(_tableTag: Tag)
      extends profile.api.Table[ChatMessagesRow](_tableTag, "chat_messages") {

    def * = (
      (
        id,
        senderId,
        recipientId,
        groupId,
        replyToId,
        content,
        contentType,
        timestamp,
      ),
    ).mapTo[ChatMessagesRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        senderId,
        recipientId,
        groupId,
        replyToId,
        content,
        contentType,
        timestamp,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ => (ChatMessagesRow.apply _).tupled((_1.get, _2, _3, _4, _5, _6, _7, _8)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column sender_id SqlType(uuid), Default(None) */
    val senderId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("sender_id", O.Default(None))

    /** Database column recipient_id SqlType(uuid), Default(None) */
    val recipientId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("recipient_id", O.Default(None))

    /** Database column group_id SqlType(uuid), Default(None) */
    val groupId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("group_id", O.Default(None))

    /** Database column reply_to_id SqlType(uuid), Default(None) */
    val replyToId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("reply_to_id", O.Default(None))

    /** Database column content SqlType(text), Default(None) */
    val content: Rep[Option[String]] = column[Option[String]]("content", O.Default(None))

    /** Database column content_type SqlType(varchar), Default(None) */
    val contentType: Rep[Option[String]] = column[Option[String]]("content_type", O.Default(None))

    /** Database column timestamp SqlType(timestamp) */
    val timestamp: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("timestamp")

    /** Foreign key referencing ChatGroups (database name chat_messages_group_id_fkey) */
    lazy val chatGroupsFk = foreignKey("chat_messages_group_id_fkey", groupId, ChatGroups)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name chat_messages_recipient_id_fkey) */
    lazy val userRoleFk2 = foreignKey("chat_messages_recipient_id_fkey", recipientId, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name chat_messages_sender_id_fkey) */
    lazy val userRoleFk3 = foreignKey("chat_messages_sender_id_fkey", senderId, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Index over (senderId,recipientId) (database name idx_chat_messages_sender_recipient) */
    val index1 = index("idx_chat_messages_sender_recipient", (senderId, recipientId))

    /** Index over (timestamp) (database name idx_chat_messages_timestamp) */
    val index2 = index("idx_chat_messages_timestamp", timestamp)
  }

  /** Collection-like TableQuery object for table ChatMessages */
  lazy val ChatMessages = new TableQuery(tag => new ChatMessages(tag))

  /**
   * Entity class storing rows of table Configuration
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param confKey
   *   Database column conf_key SqlType(varchar)
   * @param value
   *   Database column value SqlType(varchar), Default(None)
   * @param additionalFields
   *   Database column additional_fields SqlType(jsonb), Default(None)
   */
  case class ConfigurationRow(
    id: java.util.UUID,
    confKey: String,
    value: Option[String] = None,
    additionalFields: Option[io.circe.Json] = None,
  )

  /** GetResult implicit for fetching ConfigurationRow objects using plain SQL queries */
  implicit def GetResultConfigurationRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[String]],
    e3: GR[Option[io.circe.Json]],
  ): GR[ConfigurationRow] = GR {
    prs =>
      import prs._
      (ConfigurationRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<?[String],
        <<?[io.circe.Json],
      ))
  }

  /**
   * Table description of table configuration. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Configuration(_tableTag: Tag)
      extends profile.api.Table[ConfigurationRow](_tableTag, "configuration") {
    def * = ((id, confKey, value, additionalFields)).mapTo[ConfigurationRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(confKey), value, additionalFields)).shaped.<>(
      { r =>
        import r._; _1.map(_ => (ConfigurationRow.apply _).tupled((_1.get, _2.get, _3, _4)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column conf_key SqlType(varchar) */
    val confKey: Rep[String] = column[String]("conf_key")

    /** Database column value SqlType(varchar), Default(None) */
    val value: Rep[Option[String]] = column[Option[String]]("value", O.Default(None))

    /** Database column additional_fields SqlType(jsonb), Default(None) */
    val additionalFields: Rep[Option[io.circe.Json]] =
      column[Option[io.circe.Json]]("additional_fields", O.Default(None))

    /** Uniqueness Index over (confKey) (database name configuration_conf_key_key) */
    val index1 = index("configuration_conf_key_key", confKey, unique = true)
  }

  /** Collection-like TableQuery object for table Configuration */
  lazy val Configuration = new TableQuery(tag => new Configuration(tag))

  /**
   * Entity class storing rows of table ContactAddress
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param dictAddressTypeId
   *   Database column dict_address_type_id SqlType(uuid)
   * @param street1
   *   Database column street1 SqlType(varchar), Default(None)
   * @param street2
   *   Database column street2 SqlType(varchar), Default(None)
   * @param city
   *   Database column city SqlType(varchar), Default(None)
   * @param dictStateId
   *   Database column dict_state_id SqlType(uuid), Default(None)
   * @param zipCode
   *   Database column zip_code SqlType(varchar), Default(None)
   * @param dictCountryId
   *   Database column dict_country_id SqlType(uuid), Default(None)
   * @param isPrimary
   *   Database column is_primary SqlType(bool)
   */
  case class ContactAddressRow(
    id: java.util.UUID,
    dictAddressTypeId: java.util.UUID,
    street1: Option[String] = None,
    street2: Option[String] = None,
    city: Option[String] = None,
    dictStateId: Option[java.util.UUID] = None,
    zipCode: Option[String] = None,
    dictCountryId: Option[java.util.UUID] = None,
    isPrimary: Boolean,
  )

  /** GetResult implicit for fetching ContactAddressRow objects using plain SQL queries */
  implicit def GetResultContactAddressRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[String]],
    e2: GR[Option[java.util.UUID]],
    e3: GR[Boolean],
  ): GR[ContactAddressRow] = GR {
    prs =>
      import prs._
      (ContactAddressRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table contact_address. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class ContactAddress(_tableTag: Tag)
      extends profile.api.Table[ContactAddressRow](_tableTag, "contact_address") {

    def * = (
      (
        id,
        dictAddressTypeId,
        street1,
        street2,
        city,
        dictStateId,
        zipCode,
        dictCountryId,
        isPrimary,
      ),
    ).mapTo[ContactAddressRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(dictAddressTypeId),
        street1,
        street2,
        city,
        dictStateId,
        zipCode,
        dictCountryId,
        Rep.Some(isPrimary),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (ContactAddressRow.apply _).tupled((_1.get, _2.get, _3, _4, _5, _6, _7, _8, _9.get)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column dict_address_type_id SqlType(uuid) */
    val dictAddressTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dict_address_type_id")

    /** Database column street1 SqlType(varchar), Default(None) */
    val street1: Rep[Option[String]] = column[Option[String]]("street1", O.Default(None))

    /** Database column street2 SqlType(varchar), Default(None) */
    val street2: Rep[Option[String]] = column[Option[String]]("street2", O.Default(None))

    /** Database column city SqlType(varchar), Default(None) */
    val city: Rep[Option[String]] = column[Option[String]]("city", O.Default(None))

    /** Database column dict_state_id SqlType(uuid), Default(None) */
    val dictStateId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_state_id", O.Default(None))

    /** Database column zip_code SqlType(varchar), Default(None) */
    val zipCode: Rep[Option[String]] = column[Option[String]]("zip_code", O.Default(None))

    /** Database column dict_country_id SqlType(uuid), Default(None) */
    val dictCountryId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_country_id", O.Default(None))

    /** Database column is_primary SqlType(bool) */
    val isPrimary: Rep[Boolean] = column[Boolean]("is_primary")

    /**
     * Foreign key referencing DictAddressType (database name fk_contact_address_dict_address_type)
     */
    lazy val dictAddressTypeFk = foreignKey(
      "fk_contact_address_dict_address_type",
      dictAddressTypeId,
      DictAddressType,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing DictCountries (database name fk_contact_address_dict_country) */
    lazy val dictCountriesFk =
      foreignKey("fk_contact_address_dict_country", dictCountryId, DictCountries)(
        r => Rep.Some(r.id),
        onUpdate = ForeignKeyAction.NoAction,
        onDelete = ForeignKeyAction.NoAction,
      )

    /** Foreign key referencing DictStates (database name fk_contact_address_dict_state) */
    lazy val dictStatesFk = foreignKey("fk_contact_address_dict_state", dictStateId, DictStates)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table ContactAddress */
  lazy val ContactAddress = new TableQuery(tag => new ContactAddress(tag))

  /**
   * Entity class storing rows of table ContactEmail
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param dictEmailTypeId
   *   Database column dict_email_type_id SqlType(uuid)
   * @param email
   *   Database column email SqlType(varchar), Default(None)
   * @param isPrimary
   *   Database column is_primary SqlType(bool)
   */
  case class ContactEmailRow(
    id: java.util.UUID,
    dictEmailTypeId: java.util.UUID,
    email: Option[String] = None,
    isPrimary: Boolean,
  )

  /** GetResult implicit for fetching ContactEmailRow objects using plain SQL queries */
  implicit def GetResultContactEmailRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[String]],
    e2: GR[Boolean],
  ): GR[ContactEmailRow] = GR {
    prs =>
      import prs._
      (ContactEmailRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[String],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table contact_email. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class ContactEmail(_tableTag: Tag)
      extends profile.api.Table[ContactEmailRow](_tableTag, "contact_email") {
    def * = ((id, dictEmailTypeId, email, isPrimary)).mapTo[ContactEmailRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(dictEmailTypeId), email, Rep.Some(isPrimary))).shaped.<>(
      { r =>
        import r._; _1.map(_ => (ContactEmailRow.apply _).tupled((_1.get, _2.get, _3, _4.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column dict_email_type_id SqlType(uuid) */
    val dictEmailTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dict_email_type_id")

    /** Database column email SqlType(varchar), Default(None) */
    val email: Rep[Option[String]] = column[Option[String]]("email", O.Default(None))

    /** Database column is_primary SqlType(bool) */
    val isPrimary: Rep[Boolean] = column[Boolean]("is_primary")

    /** Foreign key referencing DictEmailType (database name fk_contact_email_dict_email_type) */
    lazy val dictEmailTypeFk = foreignKey(
      "fk_contact_email_dict_email_type",
      dictEmailTypeId,
      DictEmailType,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table ContactEmail */
  lazy val ContactEmail = new TableQuery(tag => new ContactEmail(tag))

  /**
   * Entity class storing rows of table ContactPhone
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param dictPhoneTypeId
   *   Database column dict_phone_type_id SqlType(uuid)
   * @param phone
   *   Database column phone SqlType(varchar), Default(None)
   * @param isPrimary
   *   Database column is_primary SqlType(bool)
   */
  case class ContactPhoneRow(
    id: java.util.UUID,
    dictPhoneTypeId: java.util.UUID,
    phone: Option[String] = None,
    isPrimary: Boolean,
  )

  /** GetResult implicit for fetching ContactPhoneRow objects using plain SQL queries */
  implicit def GetResultContactPhoneRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[String]],
    e2: GR[Boolean],
  ): GR[ContactPhoneRow] = GR {
    prs =>
      import prs._
      (ContactPhoneRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[String],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table contact_phone. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class ContactPhone(_tableTag: Tag)
      extends profile.api.Table[ContactPhoneRow](_tableTag, "contact_phone") {
    def * = ((id, dictPhoneTypeId, phone, isPrimary)).mapTo[ContactPhoneRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(dictPhoneTypeId), phone, Rep.Some(isPrimary))).shaped.<>(
      { r =>
        import r._; _1.map(_ => (ContactPhoneRow.apply _).tupled((_1.get, _2.get, _3, _4.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column dict_phone_type_id SqlType(uuid) */
    val dictPhoneTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dict_phone_type_id")

    /** Database column phone SqlType(varchar), Default(None) */
    val phone: Rep[Option[String]] = column[Option[String]]("phone", O.Default(None))

    /** Database column is_primary SqlType(bool) */
    val isPrimary: Rep[Boolean] = column[Boolean]("is_primary")

    /** Foreign key referencing DictPhoneType (database name fk_contact_phone_dict_phone_type) */
    lazy val dictPhoneTypeFk = foreignKey(
      "fk_contact_phone_dict_phone_type",
      dictPhoneTypeId,
      DictPhoneType,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table ContactPhone */
  lazy val ContactPhone = new TableQuery(tag => new ContactPhone(tag))

  /**
   * Entity class storing rows of table DictAddressType
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictAddressTypeRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictAddressTypeRow objects using plain SQL queries */
  implicit def GetResultDictAddressTypeRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictAddressTypeRow] = GR {
    prs =>
      import prs._
      (DictAddressTypeRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_address_type. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictAddressType(_tableTag: Tag)
      extends profile.api.Table[DictAddressTypeRow](_tableTag, "dict_address_type") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictAddressTypeRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictAddressTypeRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictAddressType */
  lazy val DictAddressType = new TableQuery(tag => new DictAddressType(tag))

  /**
   * Entity class storing rows of table DictAppliesToTypes
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictAppliesToTypesRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictAppliesToTypesRow objects using plain SQL queries */
  implicit def GetResultDictAppliesToTypesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictAppliesToTypesRow] = GR {
    prs =>
      import prs._
      (DictAppliesToTypesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_applies_to_types. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictAppliesToTypes(_tableTag: Tag)
      extends profile.api.Table[DictAppliesToTypesRow](_tableTag, "dict_applies_to_types") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictAppliesToTypesRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictAppliesToTypesRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictAppliesToTypes */
  lazy val DictAppliesToTypes = new TableQuery(tag => new DictAppliesToTypes(tag))

  /**
   * Entity class storing rows of table DictAreaUnits
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictAreaUnitsRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictAreaUnitsRow objects using plain SQL queries */
  implicit def GetResultDictAreaUnitsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictAreaUnitsRow] = GR {
    prs =>
      import prs._
      (DictAreaUnitsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_area_units. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class DictAreaUnits(_tableTag: Tag)
      extends profile.api.Table[DictAreaUnitsRow](_tableTag, "dict_area_units") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictAreaUnitsRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictAreaUnitsRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictAreaUnits */
  lazy val DictAreaUnits = new TableQuery(tag => new DictAreaUnits(tag))

  /**
   * Entity class storing rows of table DictCountries
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictCountriesRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictCountriesRow objects using plain SQL queries */
  implicit def GetResultDictCountriesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictCountriesRow] = GR {
    prs =>
      import prs._
      (DictCountriesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_countries. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class DictCountries(_tableTag: Tag)
      extends profile.api.Table[DictCountriesRow](_tableTag, "dict_countries") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictCountriesRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictCountriesRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictCountries */
  lazy val DictCountries = new TableQuery(tag => new DictCountries(tag))

  /**
   * Entity class storing rows of table DictDocumentStatusType
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictDocumentStatusTypeRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictDocumentStatusTypeRow objects using plain SQL queries */
  implicit def GetResultDictDocumentStatusTypeRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictDocumentStatusTypeRow] = GR {
    prs =>
      import prs._
      (DictDocumentStatusTypeRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_document_status_type. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class DictDocumentStatusType(_tableTag: Tag)
      extends profile.api.Table[DictDocumentStatusTypeRow](_tableTag, "dict_document_status_type") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictDocumentStatusTypeRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictDocumentStatusTypeRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictDocumentStatusType */
  lazy val DictDocumentStatusType = new TableQuery(tag => new DictDocumentStatusType(tag))

  /**
   * Entity class storing rows of table DictEducationLevel
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictEducationLevelRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictEducationLevelRow objects using plain SQL queries */
  implicit def GetResultDictEducationLevelRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictEducationLevelRow] = GR {
    prs =>
      import prs._
      (DictEducationLevelRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_education_level. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictEducationLevel(_tableTag: Tag)
      extends profile.api.Table[DictEducationLevelRow](_tableTag, "dict_education_level") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictEducationLevelRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictEducationLevelRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictEducationLevel */
  lazy val DictEducationLevel = new TableQuery(tag => new DictEducationLevel(tag))

  /**
   * Entity class storing rows of table DictEmailType
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictEmailTypeRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictEmailTypeRow objects using plain SQL queries */
  implicit def GetResultDictEmailTypeRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictEmailTypeRow] = GR {
    prs =>
      import prs._
      (DictEmailTypeRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_email_type. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class DictEmailType(_tableTag: Tag)
      extends profile.api.Table[DictEmailTypeRow](_tableTag, "dict_email_type") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictEmailTypeRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictEmailTypeRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictEmailType */
  lazy val DictEmailType = new TableQuery(tag => new DictEmailType(tag))

  /**
   * Entity class storing rows of table DictEthnicity
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictEthnicityRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictEthnicityRow objects using plain SQL queries */
  implicit def GetResultDictEthnicityRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictEthnicityRow] = GR {
    prs =>
      import prs._
      (DictEthnicityRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_ethnicity. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class DictEthnicity(_tableTag: Tag)
      extends profile.api.Table[DictEthnicityRow](_tableTag, "dict_ethnicity") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictEthnicityRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictEthnicityRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictEthnicity */
  lazy val DictEthnicity = new TableQuery(tag => new DictEthnicity(tag))

  /**
   * Entity class storing rows of table DictExpensesCategoryTypes
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictExpensesCategoryTypesRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /**
   * GetResult implicit for fetching DictExpensesCategoryTypesRow objects using plain SQL queries
   */
  implicit def GetResultDictExpensesCategoryTypesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictExpensesCategoryTypesRow] = GR {
    prs =>
      import prs._
      (DictExpensesCategoryTypesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_expenses_category_types. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class DictExpensesCategoryTypes(_tableTag: Tag)
      extends profile.api.Table[DictExpensesCategoryTypesRow](
        _tableTag,
        "dict_expenses_category_types",
      ) {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictExpensesCategoryTypesRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictExpensesCategoryTypesRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictExpensesCategoryTypes */
  lazy val DictExpensesCategoryTypes = new TableQuery(tag => new DictExpensesCategoryTypes(tag))

  /**
   * Entity class storing rows of table DictExpensesTypes
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictExpensesTypesRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictExpensesTypesRow objects using plain SQL queries */
  implicit def GetResultDictExpensesTypesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictExpensesTypesRow] = GR {
    prs =>
      import prs._
      (DictExpensesTypesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_expenses_types. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictExpensesTypes(_tableTag: Tag)
      extends profile.api.Table[DictExpensesTypesRow](_tableTag, "dict_expenses_types") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictExpensesTypesRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictExpensesTypesRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictExpensesTypes */
  lazy val DictExpensesTypes = new TableQuery(tag => new DictExpensesTypes(tag))

  /**
   * Entity class storing rows of table DictGender
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictGenderRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictGenderRow objects using plain SQL queries */
  implicit def GetResultDictGenderRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictGenderRow] = GR {
    prs =>
      import prs._
      (DictGenderRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_gender. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class DictGender(_tableTag: Tag)
      extends profile.api.Table[DictGenderRow](_tableTag, "dict_gender") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictGenderRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictGenderRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictGender */
  lazy val DictGender = new TableQuery(tag => new DictGender(tag))

  /**
   * Entity class storing rows of table DictHouseGroupTypes
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictHouseGroupTypesRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictHouseGroupTypesRow objects using plain SQL queries */
  implicit def GetResultDictHouseGroupTypesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictHouseGroupTypesRow] = GR {
    prs =>
      import prs._
      (DictHouseGroupTypesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_house_group_types. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class DictHouseGroupTypes(_tableTag: Tag)
      extends profile.api.Table[DictHouseGroupTypesRow](_tableTag, "dict_house_group_types") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictHouseGroupTypesRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictHouseGroupTypesRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictHouseGroupTypes */
  lazy val DictHouseGroupTypes = new TableQuery(tag => new DictHouseGroupTypes(tag))

  /**
   * Entity class storing rows of table DictHouseStatus
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictHouseStatusRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictHouseStatusRow objects using plain SQL queries */
  implicit def GetResultDictHouseStatusRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictHouseStatusRow] = GR {
    prs =>
      import prs._
      (DictHouseStatusRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_house_status. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictHouseStatus(_tableTag: Tag)
      extends profile.api.Table[DictHouseStatusRow](_tableTag, "dict_house_status") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictHouseStatusRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictHouseStatusRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictHouseStatus */
  lazy val DictHouseStatus = new TableQuery(tag => new DictHouseStatus(tag))

  /**
   * Entity class storing rows of table Dictionary
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictionaryRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictionaryRow objects using plain SQL queries */
  implicit def GetResultDictionaryRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictionaryRow] = GR {
    prs =>
      import prs._
      (DictionaryRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dictionary. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Dictionary(_tableTag: Tag)
      extends profile.api.Table[DictionaryRow](_tableTag, "dictionary") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictionaryRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictionaryRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Foreign key referencing DictionaryType (database name dictionary_dictionary_type_id_fkey) */
    lazy val dictionaryTypeFk = foreignKey(
      "dictionary_dictionary_type_id_fkey",
      dictionaryTypeId,
      DictionaryType,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Uniqueness Index over (dictionaryTypeId,code) (database name unq_code_type) */
    val index1 = index("unq_code_type", (dictionaryTypeId, code), unique = true)
  }

  /** Collection-like TableQuery object for table Dictionary */
  lazy val Dictionary = new TableQuery(tag => new Dictionary(tag))

  /**
   * Entity class storing rows of table DictionaryType
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   * @param systemGenerated
   *   Database column system_generated SqlType(bool)
   * @param startDate
   *   Database column start_date SqlType(date)
   * @param endDate
   *   Database column end_date SqlType(date), Default(None)
   * @param tableNameX
   *   Database column table_name SqlType(varchar)
   */
  case class DictionaryTypeRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: Option[String] = None,
    createdDate: java.sql.Timestamp,
    systemGenerated: Boolean,
    startDate: Option[java.sql.Date],
    endDate: Option[java.sql.Date] = None,
    tableNameX: String,
  )

  /** GetResult implicit for fetching DictionaryTypeRow objects using plain SQL queries */
  implicit def GetResultDictionaryTypeRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[String]],
    e3: GR[java.sql.Timestamp],
    e4: GR[Boolean],
    e5: GR[Option[java.sql.Date]],
  ): GR[DictionaryTypeRow] = GR {
    prs =>
      import prs._
      (DictionaryTypeRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<?[String],
        <<[java.sql.Timestamp],
        <<[Boolean],
        <<?[java.sql.Date],
        <<?[java.sql.Date],
        <<[String],
      ))
  }

  /**
   * Table description of table dictionary_type. Objects of this class serve as prototypes for rows
   * in queries. NOTE: The following names collided with Scala method names and were disambiguated:
   * tableName
   */
  class DictionaryType(_tableTag: Tag)
      extends profile.api.Table[DictionaryTypeRow](_tableTag, "dictionary_type") {

    def * = (
      (
        id,
        code,
        description,
        displayName,
        createdDate,
        systemGenerated,
        startDate,
        endDate,
        tableNameX,
      ),
    ).mapTo[DictionaryTypeRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        displayName,
        Rep.Some(createdDate),
        Rep.Some(systemGenerated),
        startDate,
        endDate,
        Rep.Some(tableNameX),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictionaryTypeRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4,
            _5.get,
            _6.get,
            _7,
            _8,
            _9.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar), Default(None) */
    val displayName: Rep[Option[String]] = column[Option[String]]("display_name", O.Default(None))

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Database column system_generated SqlType(bool) */
    val systemGenerated: Rep[Boolean] = column[Boolean]("system_generated")

    /** Database column start_date SqlType(date) */
    val startDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("start_date")

    /** Database column end_date SqlType(date), Default(None) */
    val endDate: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("end_date", O.Default(None))

    /**
     * Database column table_name SqlType(varchar) NOTE: The name was disambiguated because it
     * collided with Slick's method Table#tableName.
     */
    val tableNameX: Rep[String] = column[String]("table_name")

    /** Uniqueness Index over (code) (database name dictionary_type_code_key) */
    val index1 = index("dictionary_type_code_key", code, unique = true)
  }

  /** Collection-like TableQuery object for table DictionaryType */
  lazy val DictionaryType = new TableQuery(tag => new DictionaryType(tag))

  /**
   * Entity class storing rows of table DictMaritalStatus
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictMaritalStatusRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictMaritalStatusRow objects using plain SQL queries */
  implicit def GetResultDictMaritalStatusRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictMaritalStatusRow] = GR {
    prs =>
      import prs._
      (DictMaritalStatusRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_marital_status. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictMaritalStatus(_tableTag: Tag)
      extends profile.api.Table[DictMaritalStatusRow](_tableTag, "dict_marital_status") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictMaritalStatusRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictMaritalStatusRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictMaritalStatus */
  lazy val DictMaritalStatus = new TableQuery(tag => new DictMaritalStatus(tag))

  /**
   * Entity class storing rows of table DictMeetingParticipantRole
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictMeetingParticipantRoleRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /**
   * GetResult implicit for fetching DictMeetingParticipantRoleRow objects using plain SQL queries
   */
  implicit def GetResultDictMeetingParticipantRoleRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictMeetingParticipantRoleRow] = GR {
    prs =>
      import prs._
      (DictMeetingParticipantRoleRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_meeting_participant_role. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class DictMeetingParticipantRole(_tableTag: Tag)
      extends profile.api.Table[DictMeetingParticipantRoleRow](
        _tableTag,
        "dict_meeting_participant_role",
      ) {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictMeetingParticipantRoleRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictMeetingParticipantRoleRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictMeetingParticipantRole */
  lazy val DictMeetingParticipantRole = new TableQuery(tag => new DictMeetingParticipantRole(tag))

  /**
   * Entity class storing rows of table DictMeetingType
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictMeetingTypeRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictMeetingTypeRow objects using plain SQL queries */
  implicit def GetResultDictMeetingTypeRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictMeetingTypeRow] = GR {
    prs =>
      import prs._
      (DictMeetingTypeRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_meeting_type. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictMeetingType(_tableTag: Tag)
      extends profile.api.Table[DictMeetingTypeRow](_tableTag, "dict_meeting_type") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictMeetingTypeRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictMeetingTypeRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictMeetingType */
  lazy val DictMeetingType = new TableQuery(tag => new DictMeetingType(tag))

  /**
   * Entity class storing rows of table DictParkingStatus
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictParkingStatusRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictParkingStatusRow objects using plain SQL queries */
  implicit def GetResultDictParkingStatusRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictParkingStatusRow] = GR {
    prs =>
      import prs._
      (DictParkingStatusRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_parking_status. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictParkingStatus(_tableTag: Tag)
      extends profile.api.Table[DictParkingStatusRow](_tableTag, "dict_parking_status") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictParkingStatusRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictParkingStatusRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictParkingStatus */
  lazy val DictParkingStatus = new TableQuery(tag => new DictParkingStatus(tag))

  /**
   * Entity class storing rows of table DictParkingTypes
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictParkingTypesRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictParkingTypesRow objects using plain SQL queries */
  implicit def GetResultDictParkingTypesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictParkingTypesRow] = GR {
    prs =>
      import prs._
      (DictParkingTypesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_parking_types. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictParkingTypes(_tableTag: Tag)
      extends profile.api.Table[DictParkingTypesRow](_tableTag, "dict_parking_types") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictParkingTypesRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictParkingTypesRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictParkingTypes */
  lazy val DictParkingTypes = new TableQuery(tag => new DictParkingTypes(tag))

  /**
   * Entity class storing rows of table DictParticipantJoinStatus
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictParticipantJoinStatusRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /**
   * GetResult implicit for fetching DictParticipantJoinStatusRow objects using plain SQL queries
   */
  implicit def GetResultDictParticipantJoinStatusRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictParticipantJoinStatusRow] = GR {
    prs =>
      import prs._
      (DictParticipantJoinStatusRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_participant_join_status. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class DictParticipantJoinStatus(_tableTag: Tag)
      extends profile.api.Table[DictParticipantJoinStatusRow](
        _tableTag,
        "dict_participant_join_status",
      ) {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictParticipantJoinStatusRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictParticipantJoinStatusRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictParticipantJoinStatus */
  lazy val DictParticipantJoinStatus = new TableQuery(tag => new DictParticipantJoinStatus(tag))

  /**
   * Entity class storing rows of table DictPdfTypes
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictPdfTypesRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictPdfTypesRow objects using plain SQL queries */
  implicit def GetResultDictPdfTypesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictPdfTypesRow] = GR {
    prs =>
      import prs._
      (DictPdfTypesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_pdf_types. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class DictPdfTypes(_tableTag: Tag)
      extends profile.api.Table[DictPdfTypesRow](_tableTag, "dict_pdf_types") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictPdfTypesRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictPdfTypesRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictPdfTypes */
  lazy val DictPdfTypes = new TableQuery(tag => new DictPdfTypes(tag))

  /**
   * Entity class storing rows of table DictPermission
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictPermissionRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictPermissionRow objects using plain SQL queries */
  implicit def GetResultDictPermissionRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictPermissionRow] = GR {
    prs =>
      import prs._
      (DictPermissionRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_permission. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class DictPermission(_tableTag: Tag)
      extends profile.api.Table[DictPermissionRow](_tableTag, "dict_permission") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictPermissionRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictPermissionRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictPermission */
  lazy val DictPermission = new TableQuery(tag => new DictPermission(tag))

  /**
   * Entity class storing rows of table DictPermissionGroup
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictPermissionGroupRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictPermissionGroupRow objects using plain SQL queries */
  implicit def GetResultDictPermissionGroupRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictPermissionGroupRow] = GR {
    prs =>
      import prs._
      (DictPermissionGroupRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_permission_group. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictPermissionGroup(_tableTag: Tag)
      extends profile.api.Table[DictPermissionGroupRow](_tableTag, "dict_permission_group") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictPermissionGroupRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictPermissionGroupRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictPermissionGroup */
  lazy val DictPermissionGroup = new TableQuery(tag => new DictPermissionGroup(tag))

  /**
   * Entity class storing rows of table DictPhoneType
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictPhoneTypeRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictPhoneTypeRow objects using plain SQL queries */
  implicit def GetResultDictPhoneTypeRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictPhoneTypeRow] = GR {
    prs =>
      import prs._
      (DictPhoneTypeRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_phone_type. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class DictPhoneType(_tableTag: Tag)
      extends profile.api.Table[DictPhoneTypeRow](_tableTag, "dict_phone_type") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictPhoneTypeRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictPhoneTypeRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictPhoneType */
  lazy val DictPhoneType = new TableQuery(tag => new DictPhoneType(tag))

  /**
   * Entity class storing rows of table DictRace
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictRaceRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictRaceRow objects using plain SQL queries */
  implicit def GetResultDictRaceRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictRaceRow] = GR {
    prs =>
      import prs._
      (DictRaceRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_race. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class DictRace(_tableTag: Tag) extends profile.api.Table[DictRaceRow](_tableTag, "dict_race") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictRaceRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictRaceRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictRace */
  lazy val DictRace = new TableQuery(tag => new DictRace(tag))

  /**
   * Entity class storing rows of table DictStates
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictStatesRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictStatesRow objects using plain SQL queries */
  implicit def GetResultDictStatesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictStatesRow] = GR {
    prs =>
      import prs._
      (DictStatesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_states. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class DictStates(_tableTag: Tag)
      extends profile.api.Table[DictStatesRow](_tableTag, "dict_states") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictStatesRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictStatesRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictStates */
  lazy val DictStates = new TableQuery(tag => new DictStates(tag))

  /**
   * Entity class storing rows of table DictWorkApprovalStatus
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictWorkApprovalStatusRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictWorkApprovalStatusRow objects using plain SQL queries */
  implicit def GetResultDictWorkApprovalStatusRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictWorkApprovalStatusRow] = GR {
    prs =>
      import prs._
      (DictWorkApprovalStatusRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_work_approval_status. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class DictWorkApprovalStatus(_tableTag: Tag)
      extends profile.api.Table[DictWorkApprovalStatusRow](_tableTag, "dict_work_approval_status") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictWorkApprovalStatusRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictWorkApprovalStatusRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictWorkApprovalStatus */
  lazy val DictWorkApprovalStatus = new TableQuery(tag => new DictWorkApprovalStatus(tag))

  /**
   * Entity class storing rows of table DictWorkDuration
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictWorkDurationRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictWorkDurationRow objects using plain SQL queries */
  implicit def GetResultDictWorkDurationRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictWorkDurationRow] = GR {
    prs =>
      import prs._
      (DictWorkDurationRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_work_duration. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class DictWorkDuration(_tableTag: Tag)
      extends profile.api.Table[DictWorkDurationRow](_tableTag, "dict_work_duration") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictWorkDurationRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictWorkDurationRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictWorkDuration */
  lazy val DictWorkDuration = new TableQuery(tag => new DictWorkDuration(tag))

  /**
   * Entity class storing rows of table DictWorkStatus
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictWorkStatusRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictWorkStatusRow objects using plain SQL queries */
  implicit def GetResultDictWorkStatusRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictWorkStatusRow] = GR {
    prs =>
      import prs._
      (DictWorkStatusRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_work_status. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class DictWorkStatus(_tableTag: Tag)
      extends profile.api.Table[DictWorkStatusRow](_tableTag, "dict_work_status") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictWorkStatusRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictWorkStatusRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictWorkStatus */
  lazy val DictWorkStatus = new TableQuery(tag => new DictWorkStatus(tag))

  /**
   * Entity class storing rows of table DictWorkTypes
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param dictionaryTypeId
   *   Database column dictionary_type_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param inactivateDate
   *   Database column inactivate_date SqlType(timestamp), Default(None)
   */
  case class DictWorkTypesRow(
    id: java.util.UUID,
    code: String,
    description: String,
    displayName: String,
    dictionaryTypeId: java.util.UUID,
    active: Boolean = true,
    inactivateDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching DictWorkTypesRow objects using plain SQL queries */
  implicit def GetResultDictWorkTypesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[DictWorkTypesRow] = GR {
    prs =>
      import prs._
      (DictWorkTypesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table dict_work_types. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class DictWorkTypes(_tableTag: Tag)
      extends profile.api.Table[DictWorkTypesRow](_tableTag, "dict_work_types") {

    def * = ((id, code, description, displayName, dictionaryTypeId, active, inactivateDate)).mapTo[
      DictWorkTypesRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(code),
        Rep.Some(description),
        Rep.Some(displayName),
        Rep.Some(dictionaryTypeId),
        Rep.Some(active),
        inactivateDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (DictWorkTypesRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))
  }

  /** Collection-like TableQuery object for table DictWorkTypes */
  lazy val DictWorkTypes = new TableQuery(tag => new DictWorkTypes(tag))

  /**
   * Entity class storing rows of table EventNotification
   * @param id
   *   Database column id SqlType(uuid)
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid)
   * @param referenceId
   *   Database column reference_id SqlType(uuid), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   * @param updatedDate
   *   Database column updated_date SqlType(timestamp)
   * @param active
   *   Database column active SqlType(bool), Default(Some(true))
   * @param displayMessage
   *   Database column display_message SqlType(varchar), Default(None)
   * @param reason
   *   Database column reason SqlType(varchar), Default(None)
   * @param dueDate
   *   Database column due_date SqlType(timestamp), Default(None)
   * @param inactiveDate
   *   Database column inactive_date SqlType(timestamp), Default(None)
   * @param image
   *   Database column image SqlType(varchar), Default(None)
   */
  case class EventNotificationRow(
    id: java.util.UUID,
    userRoleId: java.util.UUID,
    referenceId: Option[java.util.UUID] = None,
    createdDate: java.sql.Timestamp,
    updatedDate: java.sql.Timestamp,
    active: Option[Boolean] = Some(true),
    displayMessage: Option[String] = None,
    reason: Option[String] = None,
    dueDate: Option[java.sql.Timestamp] = None,
    inactiveDate: Option[java.sql.Timestamp] = None,
    image: Option[String] = None,
  )

  /** GetResult implicit for fetching EventNotificationRow objects using plain SQL queries */
  implicit def GetResultEventNotificationRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.util.UUID]],
    e2: GR[java.sql.Timestamp],
    e3: GR[Option[Boolean]],
    e4: GR[Option[String]],
    e5: GR[Option[java.sql.Timestamp]],
  ): GR[EventNotificationRow] = GR {
    prs =>
      import prs._
      (EventNotificationRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
        <<?[Boolean],
        <<?[String],
        <<?[String],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<?[String],
      ))
  }

  /**
   * Table description of table event_notification. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class EventNotification(_tableTag: Tag)
      extends profile.api.Table[EventNotificationRow](_tableTag, "event_notification") {

    def * = (
      (
        id,
        userRoleId,
        referenceId,
        createdDate,
        updatedDate,
        active,
        displayMessage,
        reason,
        dueDate,
        inactiveDate,
        image,
      ),
    ).mapTo[EventNotificationRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(userRoleId),
        referenceId,
        Rep.Some(createdDate),
        Rep.Some(updatedDate),
        active,
        displayMessage,
        reason,
        dueDate,
        inactiveDate,
        image,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (EventNotificationRow.apply _).tupled((
            _1.get,
            _2.get,
            _3,
            _4.get,
            _5.get,
            _6,
            _7,
            _8,
            _9,
            _10,
            _11,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid) */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id")

    /** Database column user_role_id SqlType(uuid) */
    val userRoleId: Rep[java.util.UUID] = column[java.util.UUID]("user_role_id")

    /** Database column reference_id SqlType(uuid), Default(None) */
    val referenceId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("reference_id", O.Default(None))

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Database column updated_date SqlType(timestamp) */
    val updatedDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_date")

    /** Database column active SqlType(bool), Default(Some(true)) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(Some(true)))

    /** Database column display_message SqlType(varchar), Default(None) */
    val displayMessage: Rep[Option[String]] =
      column[Option[String]]("display_message", O.Default(None))

    /** Database column reason SqlType(varchar), Default(None) */
    val reason: Rep[Option[String]] = column[Option[String]]("reason", O.Default(None))

    /** Database column due_date SqlType(timestamp), Default(None) */
    val dueDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("due_date", O.Default(None))

    /** Database column inactive_date SqlType(timestamp), Default(None) */
    val inactiveDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("inactive_date", O.Default(None))

    /** Database column image SqlType(varchar), Default(None) */
    val image: Rep[Option[String]] = column[Option[String]]("image", O.Default(None))

    /** Foreign key referencing UserRole (database name event_notification_user_role_id_fkey) */
    lazy val userRoleFk = foreignKey("event_notification_user_role_id_fkey", userRoleId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table EventNotification */
  lazy val EventNotification = new TableQuery(tag => new EventNotification(tag))

  /**
   * Entity class storing rows of table Expenses
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param description
   *   Database column description SqlType(varchar)
   * @param expensesCategory
   *   Database column expenses_category SqlType(uuid)
   * @param expensesType
   *   Database column expenses_type SqlType(uuid)
   * @param appliesTo
   *   Database column applies_to SqlType(uuid)
   * @param blockId
   *   Database column block_id SqlType(uuid), Default(None)
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param amount
   *   Database column amount SqlType(numeric)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param spendDate
   *   Database column spend_date SqlType(date)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   */
  case class ExpensesRow(
    id: java.util.UUID,
    description: String,
    expensesCategory: java.util.UUID,
    expensesType: java.util.UUID,
    appliesTo: java.util.UUID,
    blockId: Option[java.util.UUID] = None,
    houseId: Option[java.util.UUID] = None,
    amount: scala.math.BigDecimal,
    active: Boolean = true,
    spendDate: java.sql.Date,
    createdDate: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching ExpensesRow objects using plain SQL queries */
  implicit def GetResultExpensesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[java.util.UUID]],
    e3: GR[scala.math.BigDecimal],
    e4: GR[Boolean],
    e5: GR[java.sql.Date],
    e6: GR[java.sql.Timestamp],
  ): GR[ExpensesRow] = GR {
    prs =>
      import prs._
      (ExpensesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<[scala.math.BigDecimal],
        <<[Boolean],
        <<[java.sql.Date],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table expenses. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Expenses(_tableTag: Tag) extends profile.api.Table[ExpensesRow](_tableTag, "expenses") {

    def * = (
      (
        id,
        description,
        expensesCategory,
        expensesType,
        appliesTo,
        blockId,
        houseId,
        amount,
        active,
        spendDate,
        createdDate,
      ),
    ).mapTo[ExpensesRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(description),
        Rep.Some(expensesCategory),
        Rep.Some(expensesType),
        Rep.Some(appliesTo),
        blockId,
        houseId,
        Rep.Some(amount),
        Rep.Some(active),
        Rep.Some(spendDate),
        Rep.Some(createdDate),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (ExpensesRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6,
            _7,
            _8.get,
            _9.get,
            _10.get,
            _11.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column expenses_category SqlType(uuid) */
    val expensesCategory: Rep[java.util.UUID] = column[java.util.UUID]("expenses_category")

    /** Database column expenses_type SqlType(uuid) */
    val expensesType: Rep[java.util.UUID] = column[java.util.UUID]("expenses_type")

    /** Database column applies_to SqlType(uuid) */
    val appliesTo: Rep[java.util.UUID] = column[java.util.UUID]("applies_to")

    /** Database column block_id SqlType(uuid), Default(None) */
    val blockId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("block_id", O.Default(None))

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column amount SqlType(numeric) */
    val amount: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("amount")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column spend_date SqlType(date) */
    val spendDate: Rep[java.sql.Date] = column[java.sql.Date]("spend_date")

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Foreign key referencing DictAppliesToTypes (database name expenses_applies_to_fkey) */
    lazy val dictAppliesToTypesFk = foreignKey(
      "expenses_applies_to_fkey",
      appliesTo,
      DictAppliesToTypes,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /**
     * Foreign key referencing DictExpensesCategoryTypes (database name
     * expenses_expenses_category_fkey)
     */
    lazy val dictExpensesCategoryTypesFk = foreignKey(
      "expenses_expenses_category_fkey",
      expensesCategory,
      DictExpensesCategoryTypes,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing DictExpensesTypes (database name expenses_expenses_type_fkey) */
    lazy val dictExpensesTypesFk = foreignKey(
      "expenses_expenses_type_fkey",
      expensesType,
      DictExpensesTypes,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table Expenses */
  lazy val Expenses = new TableQuery(tag => new Expenses(tag))

  /**
   * Entity class storing rows of table FileChunks
   * @param chunkId
   *   Database column chunk_id SqlType(uuid), PrimaryKey
   * @param fileId
   *   Database column file_id SqlType(uuid)
   * @param chunkNumber
   *   Database column chunk_number SqlType(int4)
   * @param chunkData
   *   Database column chunk_data SqlType(bytea)
   */
  case class FileChunksRow(
    chunkId: java.util.UUID,
    fileId: java.util.UUID,
    chunkNumber: Int,
    chunkData: Array[Byte],
  )

  /** GetResult implicit for fetching FileChunksRow objects using plain SQL queries */
  implicit def GetResultFileChunksRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Int],
    e2: GR[Array[Byte]],
  ): GR[FileChunksRow] = GR {
    prs =>
      import prs._
      (FileChunksRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[Int],
        <<[Array[Byte]],
      ))
  }

  /**
   * Table description of table file_chunks. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class FileChunks(_tableTag: Tag)
      extends profile.api.Table[FileChunksRow](_tableTag, "file_chunks") {
    def * = ((chunkId, fileId, chunkNumber, chunkData)).mapTo[FileChunksRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(chunkId), Rep.Some(fileId), Rep.Some(chunkNumber), Rep.Some(chunkData))).shaped.<>(
        { r =>
          import r._; _1.map(_ => (FileChunksRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column chunk_id SqlType(uuid), PrimaryKey */
    val chunkId: Rep[java.util.UUID] = column[java.util.UUID]("chunk_id", O.PrimaryKey)

    /** Database column file_id SqlType(uuid) */
    val fileId: Rep[java.util.UUID] = column[java.util.UUID]("file_id")

    /** Database column chunk_number SqlType(int4) */
    val chunkNumber: Rep[Int] = column[Int]("chunk_number")

    /** Database column chunk_data SqlType(bytea) */
    val chunkData: Rep[Array[Byte]] = column[Array[Byte]]("chunk_data")

    /** Foreign key referencing Files (database name file_chunks_file_id_fkey) */
    lazy val filesFk = foreignKey("file_chunks_file_id_fkey", fileId, Files)(
      r => r.fileId,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.Cascade,
    )

    /**
     * Uniqueness Index over (fileId,chunkNumber) (database name
     * file_chunks_file_id_chunk_number_key)
     */
    val index1 = index("file_chunks_file_id_chunk_number_key", (fileId, chunkNumber), unique = true)
  }

  /** Collection-like TableQuery object for table FileChunks */
  lazy val FileChunks = new TableQuery(tag => new FileChunks(tag))

  /**
   * Entity class storing rows of table FilePermissions
   * @param permissionId
   *   Database column permission_id SqlType(uuid), PrimaryKey
   * @param fileId
   *   Database column file_id SqlType(uuid)
   * @param userId
   *   Database column user_id SqlType(uuid)
   * @param accessLevel
   *   Database column access_level SqlType(text)
   */
  case class FilePermissionsRow(
    permissionId: java.util.UUID,
    fileId: java.util.UUID,
    userId: java.util.UUID,
    accessLevel: String,
  )

  /** GetResult implicit for fetching FilePermissionsRow objects using plain SQL queries */
  implicit def GetResultFilePermissionsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
  ): GR[FilePermissionsRow] = GR {
    prs =>
      import prs._
      (FilePermissionsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
      ))
  }

  /**
   * Table description of table file_permissions. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class FilePermissions(_tableTag: Tag)
      extends profile.api.Table[FilePermissionsRow](_tableTag, "file_permissions") {
    def * = ((permissionId, fileId, userId, accessLevel)).mapTo[FilePermissionsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(permissionId),
        Rep.Some(fileId),
        Rep.Some(userId),
        Rep.Some(accessLevel),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ => (FilePermissionsRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column permission_id SqlType(uuid), PrimaryKey */
    val permissionId: Rep[java.util.UUID] = column[java.util.UUID]("permission_id", O.PrimaryKey)

    /** Database column file_id SqlType(uuid) */
    val fileId: Rep[java.util.UUID] = column[java.util.UUID]("file_id")

    /** Database column user_id SqlType(uuid) */
    val userId: Rep[java.util.UUID] = column[java.util.UUID]("user_id")

    /** Database column access_level SqlType(text) */
    val accessLevel: Rep[String] = column[String]("access_level")

    /** Foreign key referencing Files (database name file_permissions_file_id_fkey) */
    lazy val filesFk = foreignKey("file_permissions_file_id_fkey", fileId, Files)(
      r => r.fileId,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.Cascade,
    )

    /** Foreign key referencing UserRole (database name file_permissions_user_id_fkey) */
    lazy val userRoleFk = foreignKey("file_permissions_user_id_fkey", userId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.Cascade,
    )

    /**
     * Uniqueness Index over (fileId,userId) (database name file_permissions_file_id_user_id_key)
     */
    val index1 = index("file_permissions_file_id_user_id_key", (fileId, userId), unique = true)
  }

  /** Collection-like TableQuery object for table FilePermissions */
  lazy val FilePermissions = new TableQuery(tag => new FilePermissions(tag))

  /**
   * Entity class storing rows of table Files
   * @param fileId
   *   Database column file_id SqlType(uuid), PrimaryKey
   * @param fileName
   *   Database column file_name SqlType(text)
   * @param displayname
   *   Database column displayname SqlType(text)
   * @param title
   *   Database column title SqlType(text)
   * @param active
   *   Database column active SqlType(bool)
   * @param status
   *   Database column status SqlType(uuid)
   * @param ownerId
   *   Database column owner_id SqlType(uuid)
   * @param totalChunks
   *   Database column total_chunks SqlType(int4)
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class FilesRow(
    fileId: java.util.UUID,
    fileName: String,
    displayname: String,
    title: String,
    active: Boolean,
    status: java.util.UUID,
    ownerId: java.util.UUID,
    totalChunks: Int,
    createdAt: Option[java.sql.Timestamp],
  )

  /** GetResult implicit for fetching FilesRow objects using plain SQL queries */
  implicit def GetResultFilesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Boolean],
    e3: GR[Int],
    e4: GR[Option[java.sql.Timestamp]],
  ): GR[FilesRow] = GR {
    prs =>
      import prs._
      (FilesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[String],
        <<[Boolean],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[Int],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table files. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Files(_tableTag: Tag) extends profile.api.Table[FilesRow](_tableTag, "files") {

    def * = (
      (
        fileId,
        fileName,
        displayname,
        title,
        active,
        status,
        ownerId,
        totalChunks,
        createdAt,
      ),
    ).mapTo[FilesRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(fileId),
        Rep.Some(fileName),
        Rep.Some(displayname),
        Rep.Some(title),
        Rep.Some(active),
        Rep.Some(status),
        Rep.Some(ownerId),
        Rep.Some(totalChunks),
        createdAt,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (FilesRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
            _8.get,
            _9,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column file_id SqlType(uuid), PrimaryKey */
    val fileId: Rep[java.util.UUID] = column[java.util.UUID]("file_id", O.PrimaryKey)

    /** Database column file_name SqlType(text) */
    val fileName: Rep[String] = column[String]("file_name")

    /** Database column displayname SqlType(text) */
    val displayname: Rep[String] = column[String]("displayname")

    /** Database column title SqlType(text) */
    val title: Rep[String] = column[String]("title")

    /** Database column active SqlType(bool) */
    val active: Rep[Boolean] = column[Boolean]("active")

    /** Database column status SqlType(uuid) */
    val status: Rep[java.util.UUID] = column[java.util.UUID]("status")

    /** Database column owner_id SqlType(uuid) */
    val ownerId: Rep[java.util.UUID] = column[java.util.UUID]("owner_id")

    /** Database column total_chunks SqlType(int4) */
    val totalChunks: Rep[Int] = column[Int]("total_chunks")

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_at")

    /** Foreign key referencing DictDocumentStatusType (database name files_status_fkey) */
    lazy val dictDocumentStatusTypeFk = foreignKey(
      "files_status_fkey",
      status,
      DictDocumentStatusType,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing UserRole (database name files_owner_id_fkey) */
    lazy val userRoleFk = foreignKey("files_owner_id_fkey", ownerId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.Cascade,
    )
  }

  /** Collection-like TableQuery object for table Files */
  lazy val Files = new TableQuery(tag => new Files(tag))

  /**
   * Entity class storing rows of table FloorHasSubscriptions
   * @param subscriptionsId
   *   Database column subscriptions_id SqlType(uuid)
   * @param floorId
   *   Database column floor_id SqlType(uuid)
   * @param distribute
   *   Database column distribute SqlType(bool), Default(false)
   */
  case class FloorHasSubscriptionsRow(
    subscriptionsId: java.util.UUID,
    floorId: java.util.UUID,
    distribute: Boolean = false,
  )

  /** GetResult implicit for fetching FloorHasSubscriptionsRow objects using plain SQL queries */
  implicit def GetResultFloorHasSubscriptionsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Boolean],
  ): GR[FloorHasSubscriptionsRow] = GR {
    prs =>
      import prs._
      (FloorHasSubscriptionsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table floor_has_subscriptions. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class FloorHasSubscriptions(_tableTag: Tag)
      extends profile.api.Table[FloorHasSubscriptionsRow](_tableTag, "floor_has_subscriptions") {
    def * = ((subscriptionsId, floorId, distribute)).mapTo[FloorHasSubscriptionsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(subscriptionsId), Rep.Some(floorId), Rep.Some(distribute))).shaped.<>(
      { r =>
        import r._; _1.map(_ => (FloorHasSubscriptionsRow.apply _).tupled((_1.get, _2.get, _3.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column subscriptions_id SqlType(uuid) */
    val subscriptionsId: Rep[java.util.UUID] = column[java.util.UUID]("subscriptions_id")

    /** Database column floor_id SqlType(uuid) */
    val floorId: Rep[java.util.UUID] = column[java.util.UUID]("floor_id")

    /** Database column distribute SqlType(bool), Default(false) */
    val distribute: Rep[Boolean] = column[Boolean]("distribute", O.Default(false))

    /** Primary key of FloorHasSubscriptions (database name pk_floor_has_subscriptions) */
    val pk = primaryKey("pk_floor_has_subscriptions", (subscriptionsId, floorId))

    /** Foreign key referencing Floors (database name floor_has_subscriptions_floor_id_fkey) */
    lazy val floorsFk = foreignKey("floor_has_subscriptions_floor_id_fkey", floorId, Floors)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /**
     * Foreign key referencing Subscriptions (database name
     * floor_has_subscriptions_subscriptions_id_fkey)
     */
    lazy val subscriptionsFk = foreignKey(
      "floor_has_subscriptions_subscriptions_id_fkey",
      subscriptionsId,
      Subscriptions,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table FloorHasSubscriptions */
  lazy val FloorHasSubscriptions = new TableQuery(tag => new FloorHasSubscriptions(tag))

  /**
   * Entity class storing rows of table Floors
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param number
   *   Database column number SqlType(int4)
   * @param blockId
   *   Database column block_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(Some(true))
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   */
  case class FloorsRow(
    id: java.util.UUID,
    number: Int,
    blockId: java.util.UUID,
    active: Option[Boolean] = Some(true),
    createdDate: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching FloorsRow objects using plain SQL queries */
  implicit def GetResultFloorsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Int],
    e2: GR[Option[Boolean]],
    e3: GR[java.sql.Timestamp],
  ): GR[FloorsRow] = GR {
    prs =>
      import prs._
      (FloorsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[Int],
        <<[java.util.UUID],
        <<?[Boolean],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table floors. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Floors(_tableTag: Tag) extends profile.api.Table[FloorsRow](_tableTag, "floors") {
    def * = ((id, number, blockId, active, createdDate)).mapTo[FloorsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(number),
        Rep.Some(blockId),
        active,
        Rep.Some(createdDate),
      ),
    ).shaped.<>(
      { r =>
        import r._; _1.map(_ => (FloorsRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column number SqlType(int4) */
    val number: Rep[Int] = column[Int]("number")

    /** Database column block_id SqlType(uuid) */
    val blockId: Rep[java.util.UUID] = column[java.util.UUID]("block_id")

    /** Database column active SqlType(bool), Default(Some(true)) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(Some(true)))

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Foreign key referencing Blocks (database name floors_block_id_fkey) */
    lazy val blocksFk = foreignKey("floors_block_id_fkey", blockId, Blocks)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Floors */
  lazy val Floors = new TableQuery(tag => new Floors(tag))

  /**
   * Entity class storing rows of table FlywaySchemaHistory
   * @param installedRank
   *   Database column installed_rank SqlType(int4), PrimaryKey
   * @param version
   *   Database column version SqlType(varchar), Length(50,true), Default(None)
   * @param description
   *   Database column description SqlType(varchar), Length(200,true)
   * @param `type`
   *   Database column type SqlType(varchar), Length(20,true)
   * @param script
   *   Database column script SqlType(varchar), Length(1000,true)
   * @param checksum
   *   Database column checksum SqlType(int4), Default(None)
   * @param installedBy
   *   Database column installed_by SqlType(varchar), Length(100,true)
   * @param installedOn
   *   Database column installed_on SqlType(timestamp)
   * @param executionTime
   *   Database column execution_time SqlType(int4)
   * @param success
   *   Database column success SqlType(bool)
   */
  case class FlywaySchemaHistoryRow(
    installedRank: Int,
    version: Option[String] = None,
    description: String,
    `type`: String,
    script: String,
    checksum: Option[Int] = None,
    installedBy: String,
    installedOn: java.sql.Timestamp,
    executionTime: Int,
    success: Boolean,
  )

  /** GetResult implicit for fetching FlywaySchemaHistoryRow objects using plain SQL queries */
  implicit def GetResultFlywaySchemaHistoryRow(implicit
    e0: GR[Int],
    e1: GR[Option[String]],
    e2: GR[String],
    e3: GR[Option[Int]],
    e4: GR[java.sql.Timestamp],
    e5: GR[Boolean],
  ): GR[FlywaySchemaHistoryRow] = GR {
    prs =>
      import prs._
      (FlywaySchemaHistoryRow.apply _).tupled((
        <<[Int],
        <<?[String],
        <<[String],
        <<[String],
        <<[String],
        <<?[Int],
        <<[String],
        <<[java.sql.Timestamp],
        <<[Int],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table flyway_schema_history. Objects of this class serve as prototypes for
   * rows in queries. NOTE: The following names collided with Scala keywords and were escaped: type
   */
  class FlywaySchemaHistory(_tableTag: Tag)
      extends profile.api.Table[FlywaySchemaHistoryRow](_tableTag, "flyway_schema_history") {

    def * = (
      (
        installedRank,
        version,
        description,
        `type`,
        script,
        checksum,
        installedBy,
        installedOn,
        executionTime,
        success,
      ),
    ).mapTo[FlywaySchemaHistoryRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(installedRank),
        version,
        Rep.Some(description),
        Rep.Some(`type`),
        Rep.Some(script),
        checksum,
        Rep.Some(installedBy),
        Rep.Some(installedOn),
        Rep.Some(executionTime),
        Rep.Some(success),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (FlywaySchemaHistoryRow.apply _).tupled((
            _1.get,
            _2,
            _3.get,
            _4.get,
            _5.get,
            _6,
            _7.get,
            _8.get,
            _9.get,
            _10.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column installed_rank SqlType(int4), PrimaryKey */
    val installedRank: Rep[Int] = column[Int]("installed_rank", O.PrimaryKey)

    /** Database column version SqlType(varchar), Length(50,true), Default(None) */
    val version: Rep[Option[String]] =
      column[Option[String]]("version", O.Length(50, varying = true), O.Default(None))

    /** Database column description SqlType(varchar), Length(200,true) */
    val description: Rep[String] = column[String]("description", O.Length(200, varying = true))

    /**
     * Database column type SqlType(varchar), Length(20,true) NOTE: The name was escaped because it
     * collided with a Scala keyword.
     */
    val `type`: Rep[String] = column[String]("type", O.Length(20, varying = true))

    /** Database column script SqlType(varchar), Length(1000,true) */
    val script: Rep[String] = column[String]("script", O.Length(1000, varying = true))

    /** Database column checksum SqlType(int4), Default(None) */
    val checksum: Rep[Option[Int]] = column[Option[Int]]("checksum", O.Default(None))

    /** Database column installed_by SqlType(varchar), Length(100,true) */
    val installedBy: Rep[String] = column[String]("installed_by", O.Length(100, varying = true))

    /** Database column installed_on SqlType(timestamp) */
    val installedOn: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("installed_on")

    /** Database column execution_time SqlType(int4) */
    val executionTime: Rep[Int] = column[Int]("execution_time")

    /** Database column success SqlType(bool) */
    val success: Rep[Boolean] = column[Boolean]("success")

    /** Index over (success) (database name flyway_schema_history_s_idx) */
    val index1 = index("flyway_schema_history_s_idx", success)
  }

  /** Collection-like TableQuery object for table FlywaySchemaHistory */
  lazy val FlywaySchemaHistory = new TableQuery(tag => new FlywaySchemaHistory(tag))

  /**
   * Entity class storing rows of table GeoFence
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   * @param updatedAt
   *   Database column updated_at SqlType(timestamp)
   * @param createdBy
   *   Database column created_by SqlType(uuid)
   * @param updatedBy
   *   Database column updated_by SqlType(uuid)
   * @param geo
   *   Database column geo SqlType(geometry)
   * @param active
   *   Database column active SqlType(bool)
   */
  case class GeoFenceRow(
    id: java.util.UUID,
    createdAt: java.sql.Timestamp,
    updatedAt: java.sql.Timestamp,
    createdBy: java.util.UUID,
    updatedBy: java.util.UUID,
    geo: com.vividsolutions.jts.geom.Geometry,
    active: Boolean,
  )

  /** GetResult implicit for fetching GeoFenceRow objects using plain SQL queries */
  implicit def GetResultGeoFenceRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[com.vividsolutions.jts.geom.Geometry],
    e3: GR[Boolean],
  ): GR[GeoFenceRow] = GR {
    prs =>
      import prs._
      (GeoFenceRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[com.vividsolutions.jts.geom.Geometry],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table geo_fence. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class GeoFence(_tableTag: Tag) extends profile.api.Table[GeoFenceRow](_tableTag, "geo_fence") {
    def * = ((id, createdAt, updatedAt, createdBy, updatedBy, geo, active)).mapTo[GeoFenceRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(createdAt),
        Rep.Some(updatedAt),
        Rep.Some(createdBy),
        Rep.Some(updatedBy),
        Rep.Some(geo),
        Rep.Some(active),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (GeoFenceRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7.get)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Database column updated_at SqlType(timestamp) */
    val updatedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_at")

    /** Database column created_by SqlType(uuid) */
    val createdBy: Rep[java.util.UUID] = column[java.util.UUID]("created_by")

    /** Database column updated_by SqlType(uuid) */
    val updatedBy: Rep[java.util.UUID] = column[java.util.UUID]("updated_by")

    /** Database column geo SqlType(geometry) */
    val geo: Rep[com.vividsolutions.jts.geom.Geometry] =
      column[com.vividsolutions.jts.geom.Geometry]("geo")

    /** Database column active SqlType(bool) */
    val active: Rep[Boolean] = column[Boolean]("active")

    /** Foreign key referencing UserRole (database name geo_fence_created_by_fkey) */
    lazy val userRoleFk1 = foreignKey("geo_fence_created_by_fkey", createdBy, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name geo_fence_updated_by_fkey) */
    lazy val userRoleFk2 = foreignKey("geo_fence_updated_by_fkey", updatedBy, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table GeoFence */
  lazy val GeoFence = new TableQuery(tag => new GeoFence(tag))

  /**
   * Entity class storing rows of table GeographyColumns
   * @param fTableCatalog
   *   Database column f_table_catalog SqlType(name), Default(None)
   * @param fTableSchema
   *   Database column f_table_schema SqlType(name), Default(None)
   * @param fTableName
   *   Database column f_table_name SqlType(name), Default(None)
   * @param fGeographyColumn
   *   Database column f_geography_column SqlType(name), Default(None)
   * @param coordDimension
   *   Database column coord_dimension SqlType(int4), Default(None)
   * @param srid
   *   Database column srid SqlType(int4), Default(None)
   * @param `type`
   *   Database column type SqlType(text), Default(None)
   */
  case class GeographyColumnsRow(
    fTableCatalog: Option[String] = None,
    fTableSchema: Option[String] = None,
    fTableName: Option[String] = None,
    fGeographyColumn: Option[String] = None,
    coordDimension: Option[Int] = None,
    srid: Option[Int] = None,
    `type`: Option[String] = None,
  )

  /** GetResult implicit for fetching GeographyColumnsRow objects using plain SQL queries */
  implicit def GetResultGeographyColumnsRow(implicit
    e0: GR[Option[String]],
    e1: GR[Option[Int]],
  ): GR[GeographyColumnsRow] = GR {
    prs =>
      import prs._
      (GeographyColumnsRow.apply _).tupled((
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[Int],
        <<?[Int],
        <<?[String],
      ))
  }

  /**
   * Table description of table geography_columns. Objects of this class serve as prototypes for
   * rows in queries. NOTE: The following names collided with Scala keywords and were escaped: type
   */
  class GeographyColumns(_tableTag: Tag)
      extends profile.api.Table[GeographyColumnsRow](_tableTag, "geography_columns") {

    def * = (
      (
        fTableCatalog,
        fTableSchema,
        fTableName,
        fGeographyColumn,
        coordDimension,
        srid,
        `type`,
      ),
    ).mapTo[GeographyColumnsRow]

    /** Database column f_table_catalog SqlType(name), Default(None) */
    val fTableCatalog: Rep[Option[String]] =
      column[Option[String]]("f_table_catalog", O.Default(None))

    /** Database column f_table_schema SqlType(name), Default(None) */
    val fTableSchema: Rep[Option[String]] =
      column[Option[String]]("f_table_schema", O.Default(None))

    /** Database column f_table_name SqlType(name), Default(None) */
    val fTableName: Rep[Option[String]] = column[Option[String]]("f_table_name", O.Default(None))

    /** Database column f_geography_column SqlType(name), Default(None) */
    val fGeographyColumn: Rep[Option[String]] =
      column[Option[String]]("f_geography_column", O.Default(None))

    /** Database column coord_dimension SqlType(int4), Default(None) */
    val coordDimension: Rep[Option[Int]] = column[Option[Int]]("coord_dimension", O.Default(None))

    /** Database column srid SqlType(int4), Default(None) */
    val srid: Rep[Option[Int]] = column[Option[Int]]("srid", O.Default(None))

    /**
     * Database column type SqlType(text), Default(None) NOTE: The name was escaped because it
     * collided with a Scala keyword.
     */
    val `type`: Rep[Option[String]] = column[Option[String]]("type", O.Default(None))
  }

  /** Collection-like TableQuery object for table GeographyColumns */
  lazy val GeographyColumns = new TableQuery(tag => new GeographyColumns(tag))

  /**
   * Entity class storing rows of table GeometryColumns
   * @param fTableCatalog
   *   Database column f_table_catalog SqlType(varchar), Length(256,true), Default(None)
   * @param fTableSchema
   *   Database column f_table_schema SqlType(name), Default(None)
   * @param fTableName
   *   Database column f_table_name SqlType(name), Default(None)
   * @param fGeometryColumn
   *   Database column f_geometry_column SqlType(name), Default(None)
   * @param coordDimension
   *   Database column coord_dimension SqlType(int4), Default(None)
   * @param srid
   *   Database column srid SqlType(int4), Default(None)
   * @param `type`
   *   Database column type SqlType(varchar), Length(30,true), Default(None)
   */
  case class GeometryColumnsRow(
    fTableCatalog: Option[String] = None,
    fTableSchema: Option[String] = None,
    fTableName: Option[String] = None,
    fGeometryColumn: Option[String] = None,
    coordDimension: Option[Int] = None,
    srid: Option[Int] = None,
    `type`: Option[String] = None,
  )

  /** GetResult implicit for fetching GeometryColumnsRow objects using plain SQL queries */
  implicit def GetResultGeometryColumnsRow(implicit
    e0: GR[Option[String]],
    e1: GR[Option[Int]],
  ): GR[GeometryColumnsRow] = GR {
    prs =>
      import prs._
      (GeometryColumnsRow.apply _).tupled((
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[Int],
        <<?[Int],
        <<?[String],
      ))
  }

  /**
   * Table description of table geometry_columns. Objects of this class serve as prototypes for rows
   * in queries. NOTE: The following names collided with Scala keywords and were escaped: type
   */
  class GeometryColumns(_tableTag: Tag)
      extends profile.api.Table[GeometryColumnsRow](_tableTag, "geometry_columns") {

    def * = (
      (
        fTableCatalog,
        fTableSchema,
        fTableName,
        fGeometryColumn,
        coordDimension,
        srid,
        `type`,
      ),
    ).mapTo[GeometryColumnsRow]

    /** Database column f_table_catalog SqlType(varchar), Length(256,true), Default(None) */
    val fTableCatalog: Rep[Option[String]] =
      column[Option[String]]("f_table_catalog", O.Length(256, varying = true), O.Default(None))

    /** Database column f_table_schema SqlType(name), Default(None) */
    val fTableSchema: Rep[Option[String]] =
      column[Option[String]]("f_table_schema", O.Default(None))

    /** Database column f_table_name SqlType(name), Default(None) */
    val fTableName: Rep[Option[String]] = column[Option[String]]("f_table_name", O.Default(None))

    /** Database column f_geometry_column SqlType(name), Default(None) */
    val fGeometryColumn: Rep[Option[String]] =
      column[Option[String]]("f_geometry_column", O.Default(None))

    /** Database column coord_dimension SqlType(int4), Default(None) */
    val coordDimension: Rep[Option[Int]] = column[Option[Int]]("coord_dimension", O.Default(None))

    /** Database column srid SqlType(int4), Default(None) */
    val srid: Rep[Option[Int]] = column[Option[Int]]("srid", O.Default(None))

    /**
     * Database column type SqlType(varchar), Length(30,true), Default(None) NOTE: The name was
     * escaped because it collided with a Scala keyword.
     */
    val `type`: Rep[Option[String]] =
      column[Option[String]]("type", O.Length(30, varying = true), O.Default(None))
  }

  /** Collection-like TableQuery object for table GeometryColumns */
  lazy val GeometryColumns = new TableQuery(tag => new GeometryColumns(tag))

  /**
   * Entity class storing rows of table House
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param name
   *   Database column name SqlType(varchar), Default(None)
   * @param number
   *   Database column number SqlType(int4)
   * @param houseGroup
   *   Database column house_group SqlType(uuid)
   * @param floor
   *   Database column floor SqlType(uuid), Default(None)
   * @param area
   *   Database column area SqlType(varchar), Default(None)
   * @param areaUnits
   *   Database column area_units SqlType(uuid), Default(None)
   * @param blockId
   *   Database column block_id SqlType(uuid), Default(None)
   * @param occupiedBy
   *   Database column occupied_by SqlType(uuid), Default(None)
   * @param ownerId
   *   Database column owner_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(Some(true))
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   * @param dictHouseStatusId
   *   Database column dict_house_status_id SqlType(uuid),
   *   Default(89373433-fd9d-4400-b3bc-92bd6019eec9)
   */
  case class HouseRow(
    id: java.util.UUID,
    name: Option[String] = None,
    number: Int,
    houseGroup: java.util.UUID,
    floor: Option[java.util.UUID] = None,
    area: Option[String] = None,
    areaUnits: Option[java.util.UUID] = None,
    blockId: Option[java.util.UUID] = None,
    occupiedBy: Option[java.util.UUID] = None,
    ownerId: java.util.UUID,
    active: Option[Boolean] = Some(true),
    createdDate: java.sql.Timestamp,
    dictHouseStatusId: java.util.UUID =
      java.util.UUID.fromString("89373433-fd9d-4400-b3bc-92bd6019eec9"),
  )

  /** GetResult implicit for fetching HouseRow objects using plain SQL queries */
  implicit def GetResultHouseRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[String]],
    e2: GR[Int],
    e3: GR[Option[java.util.UUID]],
    e4: GR[Option[Boolean]],
    e5: GR[java.sql.Timestamp],
  ): GR[HouseRow] = GR {
    prs =>
      import prs._
      (HouseRow.apply _).tupled((
        <<[java.util.UUID],
        <<?[String],
        <<[Int],
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<[java.util.UUID],
        <<?[Boolean],
        <<[java.sql.Timestamp],
        <<[java.util.UUID],
      ))
  }

  /**
   * Table description of table house. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class House(_tableTag: Tag) extends profile.api.Table[HouseRow](_tableTag, "house") {

    def * = (
      (
        id,
        name,
        number,
        houseGroup,
        floor,
        area,
        areaUnits,
        blockId,
        occupiedBy,
        ownerId,
        active,
        createdDate,
        dictHouseStatusId,
      ),
    ).mapTo[HouseRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        name,
        Rep.Some(number),
        Rep.Some(houseGroup),
        floor,
        area,
        areaUnits,
        blockId,
        occupiedBy,
        Rep.Some(ownerId),
        active,
        Rep.Some(createdDate),
        Rep.Some(dictHouseStatusId),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (HouseRow.apply _).tupled((
            _1.get,
            _2,
            _3.get,
            _4.get,
            _5,
            _6,
            _7,
            _8,
            _9,
            _10.get,
            _11,
            _12.get,
            _13.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column name SqlType(varchar), Default(None) */
    val name: Rep[Option[String]] = column[Option[String]]("name", O.Default(None))

    /** Database column number SqlType(int4) */
    val number: Rep[Int] = column[Int]("number")

    /** Database column house_group SqlType(uuid) */
    val houseGroup: Rep[java.util.UUID] = column[java.util.UUID]("house_group")

    /** Database column floor SqlType(uuid), Default(None) */
    val floor: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("floor", O.Default(None))

    /** Database column area SqlType(varchar), Default(None) */
    val area: Rep[Option[String]] = column[Option[String]]("area", O.Default(None))

    /** Database column area_units SqlType(uuid), Default(None) */
    val areaUnits: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("area_units", O.Default(None))

    /** Database column block_id SqlType(uuid), Default(None) */
    val blockId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("block_id", O.Default(None))

    /** Database column occupied_by SqlType(uuid), Default(None) */
    val occupiedBy: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("occupied_by", O.Default(None))

    /** Database column owner_id SqlType(uuid) */
    val ownerId: Rep[java.util.UUID] = column[java.util.UUID]("owner_id")

    /** Database column active SqlType(bool), Default(Some(true)) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(Some(true)))

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /**
     * Database column dict_house_status_id SqlType(uuid),
     * Default(89373433-fd9d-4400-b3bc-92bd6019eec9)
     */
    val dictHouseStatusId: Rep[java.util.UUID] = column[java.util.UUID](
      "dict_house_status_id",
      O.Default(java.util.UUID.fromString("89373433-fd9d-4400-b3bc-92bd6019eec9")),
    )

    /** Foreign key referencing Blocks (database name house_block_id_fkey) */
    lazy val blocksFk = foreignKey("house_block_id_fkey", blockId, Blocks)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing DictAreaUnits (database name house_area_units_fkey) */
    lazy val dictAreaUnitsFk = foreignKey("house_area_units_fkey", areaUnits, DictAreaUnits)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing DictHouseGroupTypes (database name fk_house_has_house_group) */
    lazy val dictHouseGroupTypesFk = foreignKey(
      "fk_house_has_house_group",
      houseGroup,
      DictHouseGroupTypes,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing DictHouseStatus (database name house_dict_house_status_id_fkey) */
    lazy val dictHouseStatusFk = foreignKey(
      "house_dict_house_status_id_fkey",
      dictHouseStatusId,
      DictHouseStatus,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Floors (database name house_floor_fkey) */
    lazy val floorsFk = foreignKey("house_floor_fkey", floor, Floors)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name house_occupied_by_fkey) */
    lazy val userRoleFk6 = foreignKey("house_occupied_by_fkey", occupiedBy, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name house_owner_id_fkey) */
    lazy val userRoleFk7 = foreignKey("house_owner_id_fkey", ownerId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table House */
  lazy val House = new TableQuery(tag => new House(tag))

  /**
   * Entity class storing rows of table HouseHasSubscriptions
   * @param subscriptionsId
   *   Database column subscriptions_id SqlType(uuid)
   * @param houseId
   *   Database column house_id SqlType(uuid)
   */
  case class HouseHasSubscriptionsRow(subscriptionsId: java.util.UUID, houseId: java.util.UUID)

  /** GetResult implicit for fetching HouseHasSubscriptionsRow objects using plain SQL queries */
  implicit def GetResultHouseHasSubscriptionsRow(implicit
    e0: GR[java.util.UUID],
  ): GR[HouseHasSubscriptionsRow] = GR {
    prs =>
      import prs._
      (HouseHasSubscriptionsRow.apply _).tupled((<<[java.util.UUID], <<[java.util.UUID]))
  }

  /**
   * Table description of table house_has_subscriptions. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class HouseHasSubscriptions(_tableTag: Tag)
      extends profile.api.Table[HouseHasSubscriptionsRow](_tableTag, "house_has_subscriptions") {
    def * = ((subscriptionsId, houseId)).mapTo[HouseHasSubscriptionsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(subscriptionsId), Rep.Some(houseId))).shaped.<>(
      { r =>
        import r._; _1.map(_ => (HouseHasSubscriptionsRow.apply _).tupled((_1.get, _2.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column subscriptions_id SqlType(uuid) */
    val subscriptionsId: Rep[java.util.UUID] = column[java.util.UUID]("subscriptions_id")

    /** Database column house_id SqlType(uuid) */
    val houseId: Rep[java.util.UUID] = column[java.util.UUID]("house_id")

    /** Primary key of HouseHasSubscriptions (database name pk_house_has_subscriptions) */
    val pk = primaryKey("pk_house_has_subscriptions", (subscriptionsId, houseId))

    /** Foreign key referencing House (database name house_has_subscriptions_house_id_fkey) */
    lazy val houseFk = foreignKey("house_has_subscriptions_house_id_fkey", houseId, House)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /**
     * Foreign key referencing Subscriptions (database name
     * house_has_subscriptions_subscriptions_id_fkey)
     */
    lazy val subscriptionsFk = foreignKey(
      "house_has_subscriptions_subscriptions_id_fkey",
      subscriptionsId,
      Subscriptions,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table HouseHasSubscriptions */
  lazy val HouseHasSubscriptions = new TableQuery(tag => new HouseHasSubscriptions(tag))

  /**
   * Entity class storing rows of table HouseMaintenanceSettings
   * @param id
   *   Database column id SqlType(uuid)
   * @param blockId
   *   Database column block_id SqlType(uuid)
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param month
   *   Database column month SqlType(int4)
   * @param year
   *   Database column year SqlType(int4)
   * @param cost
   *   Database column cost SqlType(numeric)
   * @param dictAreaUnitId
   *   Database column dict_area_unit_id SqlType(uuid)
   * @param updatedAt
   *   Database column updated_at SqlType(timestamp)
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class HouseMaintenanceSettingsRow(
    id: java.util.UUID,
    blockId: java.util.UUID,
    houseId: Option[java.util.UUID] = None,
    month: Int,
    year: Int,
    cost: scala.math.BigDecimal,
    dictAreaUnitId: java.util.UUID,
    updatedAt: java.sql.Timestamp,
    createdAt: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching HouseMaintenanceSettingsRow objects using plain SQL queries */
  implicit def GetResultHouseMaintenanceSettingsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.util.UUID]],
    e2: GR[Int],
    e3: GR[scala.math.BigDecimal],
    e4: GR[java.sql.Timestamp],
  ): GR[HouseMaintenanceSettingsRow] = GR {
    prs =>
      import prs._
      (HouseMaintenanceSettingsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<[Int],
        <<[Int],
        <<[scala.math.BigDecimal],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table house_maintenance_settings. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class HouseMaintenanceSettings(_tableTag: Tag)
      extends profile.api.Table[HouseMaintenanceSettingsRow](
        _tableTag,
        "house_maintenance_settings",
      ) {

    def * = ((id, blockId, houseId, month, year, cost, dictAreaUnitId, updatedAt, createdAt)).mapTo[
      HouseMaintenanceSettingsRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(blockId),
        houseId,
        Rep.Some(month),
        Rep.Some(year),
        Rep.Some(cost),
        Rep.Some(dictAreaUnitId),
        Rep.Some(updatedAt),
        Rep.Some(createdAt),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (HouseMaintenanceSettingsRow.apply _).tupled((
            _1.get,
            _2.get,
            _3,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
            _8.get,
            _9.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid) */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id")

    /** Database column block_id SqlType(uuid) */
    val blockId: Rep[java.util.UUID] = column[java.util.UUID]("block_id")

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column month SqlType(int4) */
    val month: Rep[Int] = column[Int]("month")

    /** Database column year SqlType(int4) */
    val year: Rep[Int] = column[Int]("year")

    /** Database column cost SqlType(numeric) */
    val cost: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("cost")

    /** Database column dict_area_unit_id SqlType(uuid) */
    val dictAreaUnitId: Rep[java.util.UUID] = column[java.util.UUID]("dict_area_unit_id")

    /** Database column updated_at SqlType(timestamp) */
    val updatedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_at")

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Primary key of HouseMaintenanceSettings (database name pk_house_maintenance_settings) */
    val pk = primaryKey("pk_house_maintenance_settings", (id, blockId, month, year))

    /** Foreign key referencing Blocks (database name house_maintenance_settings_block_id_fkey) */
    lazy val blocksFk = foreignKey("house_maintenance_settings_block_id_fkey", blockId, Blocks)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /**
     * Foreign key referencing DictAreaUnits (database name
     * house_maintenance_settings_dict_area_unit_id_fkey)
     */
    lazy val dictAreaUnitsFk = foreignKey(
      "house_maintenance_settings_dict_area_unit_id_fkey",
      dictAreaUnitId,
      DictAreaUnits,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing House (database name house_maintenance_settings_house_id_fkey) */
    lazy val houseFk = foreignKey("house_maintenance_settings_house_id_fkey", houseId, House)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table HouseMaintenanceSettings */
  lazy val HouseMaintenanceSettings = new TableQuery(tag => new HouseMaintenanceSettings(tag))

  /**
   * Entity class storing rows of table HouseOwnershipHistory
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param houseId
   *   Database column house_id SqlType(uuid)
   * @param ownerId
   *   Database column owner_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   */
  case class HouseOwnershipHistoryRow(
    id: java.util.UUID,
    houseId: java.util.UUID,
    ownerId: java.util.UUID,
    startDate: java.sql.Timestamp,
    endDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching HouseOwnershipHistoryRow objects using plain SQL queries */
  implicit def GetResultHouseOwnershipHistoryRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Option[java.sql.Timestamp]],
  ): GR[HouseOwnershipHistoryRow] = GR {
    prs =>
      import prs._
      (HouseOwnershipHistoryRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table house_ownership_history. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class HouseOwnershipHistory(_tableTag: Tag)
      extends profile.api.Table[HouseOwnershipHistoryRow](_tableTag, "house_ownership_history") {
    def * = ((id, houseId, ownerId, startDate, endDate)).mapTo[HouseOwnershipHistoryRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(houseId),
        Rep.Some(ownerId),
        Rep.Some(startDate),
        endDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ => (HouseOwnershipHistoryRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column house_id SqlType(uuid) */
    val houseId: Rep[java.util.UUID] = column[java.util.UUID]("house_id")

    /** Database column owner_id SqlType(uuid) */
    val ownerId: Rep[java.util.UUID] = column[java.util.UUID]("owner_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Foreign key referencing House (database name house_ownership_history_house_id_fkey) */
    lazy val houseFk = foreignKey("house_ownership_history_house_id_fkey", houseId, House)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name house_ownership_history_owner_id_fkey) */
    lazy val userRoleFk = foreignKey("house_ownership_history_owner_id_fkey", ownerId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Uniqueness Index over (houseId,ownerId,startDate) (database name unique_house_owner) */
    val index1 = index("unique_house_owner", (houseId, ownerId, startDate), unique = true)
  }

  /** Collection-like TableQuery object for table HouseOwnershipHistory */
  lazy val HouseOwnershipHistory = new TableQuery(tag => new HouseOwnershipHistory(tag))

  /**
   * Entity class storing rows of table HouseRentalDetails
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param houseId
   *   Database column house_id SqlType(uuid)
   * @param rentalPrice
   *   Database column rental_price SqlType(numeric)
   * @param leaseStartDate
   *   Database column lease_start_date SqlType(timestamp)
   * @param leaseEndDate
   *   Database column lease_end_date SqlType(timestamp), Default(None)
   * @param securityDeposit
   *   Database column security_deposit SqlType(numeric), Default(None)
   * @param tenantId
   *   Database column tenant_id SqlType(uuid), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   * @param availableFrom
   *   Database column available_from SqlType(timestamp)
   */
  case class HouseRentalDetailsRow(
    id: java.util.UUID,
    houseId: java.util.UUID,
    rentalPrice: scala.math.BigDecimal,
    leaseStartDate: java.sql.Timestamp,
    leaseEndDate: Option[java.sql.Timestamp] = None,
    securityDeposit: Option[scala.math.BigDecimal] = None,
    tenantId: Option[java.util.UUID] = None,
    createdDate: java.sql.Timestamp,
    availableFrom: Option[java.sql.Timestamp],
  )

  /** GetResult implicit for fetching HouseRentalDetailsRow objects using plain SQL queries */
  implicit def GetResultHouseRentalDetailsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[scala.math.BigDecimal],
    e2: GR[java.sql.Timestamp],
    e3: GR[Option[java.sql.Timestamp]],
    e4: GR[Option[scala.math.BigDecimal]],
    e5: GR[Option[java.util.UUID]],
  ): GR[HouseRentalDetailsRow] = GR {
    prs =>
      import prs._
      (HouseRentalDetailsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[scala.math.BigDecimal],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<?[scala.math.BigDecimal],
        <<?[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table house_rental_details. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class HouseRentalDetails(_tableTag: Tag)
      extends profile.api.Table[HouseRentalDetailsRow](_tableTag, "house_rental_details") {

    def * = (
      (
        id,
        houseId,
        rentalPrice,
        leaseStartDate,
        leaseEndDate,
        securityDeposit,
        tenantId,
        createdDate,
        availableFrom,
      ),
    ).mapTo[HouseRentalDetailsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(houseId),
        Rep.Some(rentalPrice),
        Rep.Some(leaseStartDate),
        leaseEndDate,
        securityDeposit,
        tenantId,
        Rep.Some(createdDate),
        availableFrom,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (HouseRentalDetailsRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5,
            _6,
            _7,
            _8.get,
            _9,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column house_id SqlType(uuid) */
    val houseId: Rep[java.util.UUID] = column[java.util.UUID]("house_id")

    /** Database column rental_price SqlType(numeric) */
    val rentalPrice: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("rental_price")

    /** Database column lease_start_date SqlType(timestamp) */
    val leaseStartDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("lease_start_date")

    /** Database column lease_end_date SqlType(timestamp), Default(None) */
    val leaseEndDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("lease_end_date", O.Default(None))

    /** Database column security_deposit SqlType(numeric), Default(None) */
    val securityDeposit: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("security_deposit", O.Default(None))

    /** Database column tenant_id SqlType(uuid), Default(None) */
    val tenantId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("tenant_id", O.Default(None))

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Database column available_from SqlType(timestamp) */
    val availableFrom: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("available_from")

    /** Foreign key referencing House (database name house_rental_details_house_id_fkey) */
    lazy val houseFk = foreignKey("house_rental_details_house_id_fkey", houseId, House)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name house_rental_details_tenant_id_fkey) */
    lazy val userRoleFk = foreignKey("house_rental_details_tenant_id_fkey", tenantId, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table HouseRentalDetails */
  lazy val HouseRentalDetails = new TableQuery(tag => new HouseRentalDetails(tag))

  /**
   * Entity class storing rows of table HouseSalesDetails
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param houseId
   *   Database column house_id SqlType(uuid)
   * @param salePrice
   *   Database column sale_price SqlType(numeric), Default(None)
   * @param buyerId
   *   Database column buyer_id SqlType(uuid), Default(None)
   * @param saleDate
   *   Database column sale_date SqlType(timestamp), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   * @param availableFrom
   *   Database column available_from SqlType(timestamp)
   */
  case class HouseSalesDetailsRow(
    id: java.util.UUID,
    houseId: java.util.UUID,
    salePrice: Option[scala.math.BigDecimal] = None,
    buyerId: Option[java.util.UUID] = None,
    saleDate: Option[java.sql.Timestamp] = None,
    createdDate: java.sql.Timestamp,
    availableFrom: Option[java.sql.Timestamp],
  )

  /** GetResult implicit for fetching HouseSalesDetailsRow objects using plain SQL queries */
  implicit def GetResultHouseSalesDetailsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[scala.math.BigDecimal]],
    e2: GR[Option[java.util.UUID]],
    e3: GR[Option[java.sql.Timestamp]],
    e4: GR[java.sql.Timestamp],
  ): GR[HouseSalesDetailsRow] = GR {
    prs =>
      import prs._
      (HouseSalesDetailsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[scala.math.BigDecimal],
        <<?[java.util.UUID],
        <<?[java.sql.Timestamp],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table house_sales_details. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class HouseSalesDetails(_tableTag: Tag)
      extends profile.api.Table[HouseSalesDetailsRow](_tableTag, "house_sales_details") {

    def * = ((id, houseId, salePrice, buyerId, saleDate, createdDate, availableFrom)).mapTo[
      HouseSalesDetailsRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(houseId),
        salePrice,
        buyerId,
        saleDate,
        Rep.Some(createdDate),
        availableFrom,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ => (HouseSalesDetailsRow.apply _).tupled((_1.get, _2.get, _3, _4, _5, _6.get, _7)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column house_id SqlType(uuid) */
    val houseId: Rep[java.util.UUID] = column[java.util.UUID]("house_id")

    /** Database column sale_price SqlType(numeric), Default(None) */
    val salePrice: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("sale_price", O.Default(None))

    /** Database column buyer_id SqlType(uuid), Default(None) */
    val buyerId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("buyer_id", O.Default(None))

    /** Database column sale_date SqlType(timestamp), Default(None) */
    val saleDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("sale_date", O.Default(None))

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Database column available_from SqlType(timestamp) */
    val availableFrom: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("available_from")

    /** Foreign key referencing House (database name house_sales_details_house_id_fkey) */
    lazy val houseFk = foreignKey("house_sales_details_house_id_fkey", houseId, House)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name house_sales_details_buyer_id_fkey) */
    lazy val userRoleFk = foreignKey("house_sales_details_buyer_id_fkey", buyerId, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table HouseSalesDetails */
  lazy val HouseSalesDetails = new TableQuery(tag => new HouseSalesDetails(tag))

  /**
   * Entity class storing rows of table Invoices
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param totalMonthlyExpenses
   *   Database column total_monthly_expenses SqlType(numeric), Default(0)
   * @param totalMonthlyBill
   *   Database column total_monthly_bill SqlType(numeric), Default(0)
   * @param lastReceivedAmount
   *   Database column last_received_amount SqlType(numeric), Default(0)
   * @param year
   *   Database column year SqlType(int4)
   * @param month
   *   Database column month SqlType(int4)
   * @param remainingAmount
   *   Database column remaining_amount SqlType(numeric), Default(0)
   * @param blockId
   *   Database column block_id SqlType(uuid)
   * @param dateTime
   *   Database column date_time SqlType(timestamp)
   * @param active
   *   Database column active SqlType(bool), Default(false)
   */
  case class InvoicesRow(
    id: java.util.UUID,
    totalMonthlyExpenses: scala.math.BigDecimal = scala.math.BigDecimal("0"),
    totalMonthlyBill: scala.math.BigDecimal = scala.math.BigDecimal("0"),
    lastReceivedAmount: scala.math.BigDecimal = scala.math.BigDecimal("0"),
    year: Int,
    month: Int,
    remainingAmount: scala.math.BigDecimal = scala.math.BigDecimal("0"),
    blockId: java.util.UUID,
    dateTime: java.sql.Timestamp,
    active: Boolean = false,
  )

  /** GetResult implicit for fetching InvoicesRow objects using plain SQL queries */
  implicit def GetResultInvoicesRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[scala.math.BigDecimal],
    e2: GR[Int],
    e3: GR[java.sql.Timestamp],
    e4: GR[Boolean],
  ): GR[InvoicesRow] = GR {
    prs =>
      import prs._
      (InvoicesRow.apply _).tupled((
        <<[java.util.UUID],
        <<[scala.math.BigDecimal],
        <<[scala.math.BigDecimal],
        <<[scala.math.BigDecimal],
        <<[Int],
        <<[Int],
        <<[scala.math.BigDecimal],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table invoices. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Invoices(_tableTag: Tag) extends profile.api.Table[InvoicesRow](_tableTag, "invoices") {

    def * = (
      (
        id,
        totalMonthlyExpenses,
        totalMonthlyBill,
        lastReceivedAmount,
        year,
        month,
        remainingAmount,
        blockId,
        dateTime,
        active,
      ),
    ).mapTo[InvoicesRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(totalMonthlyExpenses),
        Rep.Some(totalMonthlyBill),
        Rep.Some(lastReceivedAmount),
        Rep.Some(year),
        Rep.Some(month),
        Rep.Some(remainingAmount),
        Rep.Some(blockId),
        Rep.Some(dateTime),
        Rep.Some(active),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (InvoicesRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
            _8.get,
            _9.get,
            _10.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column total_monthly_expenses SqlType(numeric), Default(0) */
    val totalMonthlyExpenses: Rep[scala.math.BigDecimal] =
      column[scala.math.BigDecimal]("total_monthly_expenses", O.Default(scala.math.BigDecimal("0")))

    /** Database column total_monthly_bill SqlType(numeric), Default(0) */
    val totalMonthlyBill: Rep[scala.math.BigDecimal] =
      column[scala.math.BigDecimal]("total_monthly_bill", O.Default(scala.math.BigDecimal("0")))

    /** Database column last_received_amount SqlType(numeric), Default(0) */
    val lastReceivedAmount: Rep[scala.math.BigDecimal] =
      column[scala.math.BigDecimal]("last_received_amount", O.Default(scala.math.BigDecimal("0")))

    /** Database column year SqlType(int4) */
    val year: Rep[Int] = column[Int]("year")

    /** Database column month SqlType(int4) */
    val month: Rep[Int] = column[Int]("month")

    /** Database column remaining_amount SqlType(numeric), Default(0) */
    val remainingAmount: Rep[scala.math.BigDecimal] =
      column[scala.math.BigDecimal]("remaining_amount", O.Default(scala.math.BigDecimal("0")))

    /** Database column block_id SqlType(uuid) */
    val blockId: Rep[java.util.UUID] = column[java.util.UUID]("block_id")

    /** Database column date_time SqlType(timestamp) */
    val dateTime: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("date_time")

    /** Database column active SqlType(bool), Default(false) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(false))

    /** Foreign key referencing Blocks (database name invoices_block_id_fkey) */
    lazy val blocksFk = foreignKey("invoices_block_id_fkey", blockId, Blocks)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Invoices */
  lazy val Invoices = new TableQuery(tag => new Invoices(tag))

  /**
   * Entity class storing rows of table MaintenancePdf
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param societyId
   *   Database column society_id SqlType(uuid)
   * @param htmlContent
   *   Database column html_content SqlType(varchar), Default(None)
   * @param parameters
   *   Database column parameters SqlType(jsonb), Default(None)
   * @param sqlQuery
   *   Database column sql_query SqlType(varchar)
   * @param pdfTypeId
   *   Database column pdf_type_id SqlType(uuid)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   */
  case class MaintenancePdfRow(
    id: java.util.UUID,
    societyId: java.util.UUID,
    htmlContent: Option[String] = None,
    parameters: Option[io.circe.Json] = None,
    sqlQuery: String,
    pdfTypeId: java.util.UUID,
    createdDate: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching MaintenancePdfRow objects using plain SQL queries */
  implicit def GetResultMaintenancePdfRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[String]],
    e2: GR[Option[io.circe.Json]],
    e3: GR[String],
    e4: GR[java.sql.Timestamp],
  ): GR[MaintenancePdfRow] = GR {
    prs =>
      import prs._
      (MaintenancePdfRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[String],
        <<?[io.circe.Json],
        <<[String],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table maintenance_pdf. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class MaintenancePdf(_tableTag: Tag)
      extends profile.api.Table[MaintenancePdfRow](_tableTag, "maintenance_pdf") {

    def * = ((id, societyId, htmlContent, parameters, sqlQuery, pdfTypeId, createdDate)).mapTo[
      MaintenancePdfRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(societyId),
        htmlContent,
        parameters,
        Rep.Some(sqlQuery),
        Rep.Some(pdfTypeId),
        Rep.Some(createdDate),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (MaintenancePdfRow.apply _).tupled((_1.get, _2.get, _3, _4, _5.get, _6.get, _7.get)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column society_id SqlType(uuid) */
    val societyId: Rep[java.util.UUID] = column[java.util.UUID]("society_id")

    /** Database column html_content SqlType(varchar), Default(None) */
    val htmlContent: Rep[Option[String]] = column[Option[String]]("html_content", O.Default(None))

    /** Database column parameters SqlType(jsonb), Default(None) */
    val parameters: Rep[Option[io.circe.Json]] =
      column[Option[io.circe.Json]]("parameters", O.Default(None))

    /** Database column sql_query SqlType(varchar) */
    val sqlQuery: Rep[String] = column[String]("sql_query")

    /** Database column pdf_type_id SqlType(uuid) */
    val pdfTypeId: Rep[java.util.UUID] = column[java.util.UUID]("pdf_type_id")

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Foreign key referencing DictPdfTypes (database name maintenance_pdf_pdf_type_id_fkey) */
    lazy val dictPdfTypesFk = foreignKey(
      "maintenance_pdf_pdf_type_id_fkey",
      pdfTypeId,
      DictPdfTypes,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Society (database name maintenance_pdf_society_id_fkey) */
    lazy val societyFk = foreignKey("maintenance_pdf_society_id_fkey", societyId, Society)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table MaintenancePdf */
  lazy val MaintenancePdf = new TableQuery(tag => new MaintenancePdf(tag))

  /**
   * Entity class storing rows of table Notifications
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param userId
   *   Database column user_id SqlType(uuid)
   * @param message
   *   Database column message SqlType(text)
   * @param isRead
   *   Database column is_read SqlType(bool), Default(Some(false))
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class NotificationsRow(
    id: java.util.UUID,
    userId: java.util.UUID,
    message: String,
    isRead: Option[Boolean] = Some(false),
    createdAt: Option[java.sql.Timestamp],
  )

  /** GetResult implicit for fetching NotificationsRow objects using plain SQL queries */
  implicit def GetResultNotificationsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[Boolean]],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[NotificationsRow] = GR {
    prs =>
      import prs._
      (NotificationsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
        <<?[Boolean],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table notifications. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Notifications(_tableTag: Tag)
      extends profile.api.Table[NotificationsRow](_tableTag, "notifications") {
    def * = ((id, userId, message, isRead, createdAt)).mapTo[NotificationsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(userId), Rep.Some(message), isRead, createdAt)).shaped.<>(
      { r =>
        import r._; _1.map(_ => (NotificationsRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column user_id SqlType(uuid) */
    val userId: Rep[java.util.UUID] = column[java.util.UUID]("user_id")

    /** Database column message SqlType(text) */
    val message: Rep[String] = column[String]("message")

    /** Database column is_read SqlType(bool), Default(Some(false)) */
    val isRead: Rep[Option[Boolean]] = column[Option[Boolean]]("is_read", O.Default(Some(false)))

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_at")

    /** Foreign key referencing UserRole (database name notifications_user_id_fkey) */
    lazy val userRoleFk = foreignKey("notifications_user_id_fkey", userId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Notifications */
  lazy val Notifications = new TableQuery(tag => new Notifications(tag))

  /**
   * Entity class storing rows of table Parking
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param houseId
   *   Database column house_id SqlType(uuid)
   * @param parkingSlot
   *   Database column parking_slot SqlType(varchar), Length(50,true)
   * @param parkingType
   *   Database column parking_type SqlType(uuid), Default(None)
   * @param vehicleNumber
   *   Database column vehicle_number SqlType(varchar), Length(20,true), Default(None)
   * @param ownerId
   *   Database column owner_id SqlType(uuid)
   * @param occupiedBy
   *   Database column occupied_by SqlType(uuid)
   * @param status
   *   Database column status SqlType(uuid), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(Some(true))
   * @param updatedDate
   *   Database column updated_date SqlType(timestamp)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   */
  case class ParkingRow(
    id: java.util.UUID,
    houseId: java.util.UUID,
    parkingSlot: String,
    parkingType: Option[java.util.UUID] = None,
    vehicleNumber: Option[String] = None,
    ownerId: java.util.UUID,
    occupiedBy: java.util.UUID,
    status: Option[java.util.UUID] = None,
    active: Option[Boolean] = Some(true),
    updatedDate: java.sql.Timestamp,
    createdDate: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching ParkingRow objects using plain SQL queries */
  implicit def GetResultParkingRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[java.util.UUID]],
    e3: GR[Option[String]],
    e4: GR[Option[Boolean]],
    e5: GR[java.sql.Timestamp],
  ): GR[ParkingRow] = GR {
    prs =>
      import prs._
      (ParkingRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
        <<?[java.util.UUID],
        <<?[String],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<?[Boolean],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table parking. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Parking(_tableTag: Tag) extends profile.api.Table[ParkingRow](_tableTag, "parking") {

    def * = (
      (
        id,
        houseId,
        parkingSlot,
        parkingType,
        vehicleNumber,
        ownerId,
        occupiedBy,
        status,
        active,
        updatedDate,
        createdDate,
      ),
    ).mapTo[ParkingRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(houseId),
        Rep.Some(parkingSlot),
        parkingType,
        vehicleNumber,
        Rep.Some(ownerId),
        Rep.Some(occupiedBy),
        status,
        active,
        Rep.Some(updatedDate),
        Rep.Some(createdDate),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (ParkingRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4,
            _5,
            _6.get,
            _7.get,
            _8,
            _9,
            _10.get,
            _11.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column house_id SqlType(uuid) */
    val houseId: Rep[java.util.UUID] = column[java.util.UUID]("house_id")

    /** Database column parking_slot SqlType(varchar), Length(50,true) */
    val parkingSlot: Rep[String] = column[String]("parking_slot", O.Length(50, varying = true))

    /** Database column parking_type SqlType(uuid), Default(None) */
    val parkingType: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("parking_type", O.Default(None))

    /** Database column vehicle_number SqlType(varchar), Length(20,true), Default(None) */
    val vehicleNumber: Rep[Option[String]] =
      column[Option[String]]("vehicle_number", O.Length(20, varying = true), O.Default(None))

    /** Database column owner_id SqlType(uuid) */
    val ownerId: Rep[java.util.UUID] = column[java.util.UUID]("owner_id")

    /** Database column occupied_by SqlType(uuid) */
    val occupiedBy: Rep[java.util.UUID] = column[java.util.UUID]("occupied_by")

    /** Database column status SqlType(uuid), Default(None) */
    val status: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("status", O.Default(None))

    /** Database column active SqlType(bool), Default(Some(true)) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(Some(true)))

    /** Database column updated_date SqlType(timestamp) */
    val updatedDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_date")

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Foreign key referencing DictParkingStatus (database name parking_status_fkey) */
    lazy val dictParkingStatusFk = foreignKey("parking_status_fkey", status, DictParkingStatus)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing DictParkingTypes (database name parking_parking_type_fkey) */
    lazy val dictParkingTypesFk =
      foreignKey("parking_parking_type_fkey", parkingType, DictParkingTypes)(
        r => Rep.Some(r.id),
        onUpdate = ForeignKeyAction.NoAction,
        onDelete = ForeignKeyAction.NoAction,
      )

    /** Foreign key referencing House (database name parking_house_id_fkey) */
    lazy val houseFk = foreignKey("parking_house_id_fkey", houseId, House)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name parking_occupied_by_fkey) */
    lazy val userRoleFk4 = foreignKey("parking_occupied_by_fkey", occupiedBy, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name parking_owner_id_fkey) */
    lazy val userRoleFk5 = foreignKey("parking_owner_id_fkey", ownerId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Parking */
  lazy val Parking = new TableQuery(tag => new Parking(tag))

  /**
   * Entity class storing rows of table Participants
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param meetingId
   *   Database column meeting_id SqlType(uuid), Default(None)
   * @param userId
   *   Database column user_id SqlType(uuid), Default(None)
   * @param dictMeetingParticipantRoleId
   *   Database column dict_meeting_participant_role_id SqlType(uuid)
   * @param dictParticipantJoinStatusId
   *   Database column dict_participant_join_status_id SqlType(uuid)
   * @param joinedAt
   *   Database column joined_at SqlType(timestamp), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp), Default(None)
   */
  case class ParticipantsRow(
    id: java.util.UUID,
    meetingId: Option[java.util.UUID] = None,
    userId: Option[java.util.UUID] = None,
    dictMeetingParticipantRoleId: java.util.UUID,
    dictParticipantJoinStatusId: java.util.UUID,
    joinedAt: Option[java.sql.Timestamp] = None,
    createdDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching ParticipantsRow objects using plain SQL queries */
  implicit def GetResultParticipantsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.util.UUID]],
    e2: GR[Option[java.sql.Timestamp]],
  ): GR[ParticipantsRow] = GR {
    prs =>
      import prs._
      (ParticipantsRow.apply _).tupled((
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table participants. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Participants(_tableTag: Tag)
      extends profile.api.Table[ParticipantsRow](_tableTag, "participants") {

    def * = (
      (
        id,
        meetingId,
        userId,
        dictMeetingParticipantRoleId,
        dictParticipantJoinStatusId,
        joinedAt,
        createdDate,
      ),
    ).mapTo[ParticipantsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        meetingId,
        userId,
        Rep.Some(dictMeetingParticipantRoleId),
        Rep.Some(dictParticipantJoinStatusId),
        joinedAt,
        createdDate,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ => (ParticipantsRow.apply _).tupled((_1.get, _2, _3, _4.get, _5.get, _6, _7)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column meeting_id SqlType(uuid), Default(None) */
    val meetingId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("meeting_id", O.Default(None))

    /** Database column user_id SqlType(uuid), Default(None) */
    val userId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("user_id", O.Default(None))

    /** Database column dict_meeting_participant_role_id SqlType(uuid) */
    val dictMeetingParticipantRoleId: Rep[java.util.UUID] =
      column[java.util.UUID]("dict_meeting_participant_role_id")

    /** Database column dict_participant_join_status_id SqlType(uuid) */
    val dictParticipantJoinStatusId: Rep[java.util.UUID] =
      column[java.util.UUID]("dict_participant_join_status_id")

    /** Database column joined_at SqlType(timestamp), Default(None) */
    val joinedAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("joined_at", O.Default(None))

    /** Database column created_date SqlType(timestamp), Default(None) */
    val createdDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_date", O.Default(None))

    /**
     * Foreign key referencing DictMeetingParticipantRole (database name
     * participants_dict_meeting_participant_role_id_fkey)
     */
    lazy val dictMeetingParticipantRoleFk = foreignKey(
      "participants_dict_meeting_participant_role_id_fkey",
      dictMeetingParticipantRoleId,
      DictMeetingParticipantRole,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /**
     * Foreign key referencing DictParticipantJoinStatus (database name
     * participants_dict_participant_join_status_id_fkey)
     */
    lazy val dictParticipantJoinStatusFk = foreignKey(
      "participants_dict_participant_join_status_id_fkey",
      dictParticipantJoinStatusId,
      DictParticipantJoinStatus,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Schedulers (database name participants_meeting_id_fkey) */
    lazy val schedulersFk = foreignKey("participants_meeting_id_fkey", meetingId, Schedulers)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.Cascade,
    )

    /** Foreign key referencing UserRole (database name participants_user_id_fkey) */
    lazy val userRoleFk = foreignKey("participants_user_id_fkey", userId, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Participants */
  lazy val Participants = new TableQuery(tag => new Participants(tag))

  /**
   * Entity class storing rows of table PasswordResetTokens
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param username
   *   Database column username SqlType(varchar), Length(255,true)
   * @param token
   *   Database column token SqlType(varchar), Length(255,true)
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   * @param expiresAt
   *   Database column expires_at SqlType(timestamp)
   * @param used
   *   Database column used SqlType(bool), Default(false)
   */
  case class PasswordResetTokensRow(
    id: java.util.UUID,
    username: String,
    token: String,
    createdAt: java.sql.Timestamp,
    expiresAt: java.sql.Timestamp,
    used: Boolean = false,
  )

  /** GetResult implicit for fetching PasswordResetTokensRow objects using plain SQL queries */
  implicit def GetResultPasswordResetTokensRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[java.sql.Timestamp],
    e3: GR[Boolean],
  ): GR[PasswordResetTokensRow] = GR {
    prs =>
      import prs._
      (PasswordResetTokensRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table password_reset_tokens. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class PasswordResetTokens(_tableTag: Tag)
      extends profile.api.Table[PasswordResetTokensRow](_tableTag, "password_reset_tokens") {
    def * = ((id, username, token, createdAt, expiresAt, used)).mapTo[PasswordResetTokensRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(username),
        Rep.Some(token),
        Rep.Some(createdAt),
        Rep.Some(expiresAt),
        Rep.Some(used),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (PasswordResetTokensRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get)),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column username SqlType(varchar), Length(255,true) */
    val username: Rep[String] = column[String]("username", O.Length(255, varying = true))

    /** Database column token SqlType(varchar), Length(255,true) */
    val token: Rep[String] = column[String]("token", O.Length(255, varying = true))

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Database column expires_at SqlType(timestamp) */
    val expiresAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("expires_at")

    /** Database column used SqlType(bool), Default(false) */
    val used: Rep[Boolean] = column[Boolean]("used", O.Default(false))

    /** Foreign key referencing Users (database name password_reset_tokens_username_fkey) */
    lazy val usersFk = foreignKey("password_reset_tokens_username_fkey", username, Users)(
      r => r.username,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.Cascade,
    )

    /** Uniqueness Index over (token) (database name password_reset_tokens_token_key) */
    val index1 = index("password_reset_tokens_token_key", token, unique = true)
  }

  /** Collection-like TableQuery object for table PasswordResetTokens */
  lazy val PasswordResetTokens = new TableQuery(tag => new PasswordResetTokens(tag))

  /**
   * Entity class storing rows of table PermissionGroupHasPermission
   * @param dictPermissionGroupId
   *   Database column dict_permission_group_id SqlType(uuid)
   * @param dictPermissionId
   *   Database column dict_permission_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   */
  case class PermissionGroupHasPermissionRow(
    dictPermissionGroupId: java.util.UUID,
    dictPermissionId: java.util.UUID,
    startDate: Option[java.sql.Timestamp],
    endDate: Option[java.sql.Timestamp] = None,
  )

  /**
   * GetResult implicit for fetching PermissionGroupHasPermissionRow objects using plain SQL queries
   */
  implicit def GetResultPermissionGroupHasPermissionRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.sql.Timestamp]],
  ): GR[PermissionGroupHasPermissionRow] = GR {
    prs =>
      import prs._
      (PermissionGroupHasPermissionRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table permission_group_has_permission. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class PermissionGroupHasPermission(_tableTag: Tag)
      extends profile.api.Table[PermissionGroupHasPermissionRow](
        _tableTag,
        "permission_group_has_permission",
      ) {

    def * = ((dictPermissionGroupId, dictPermissionId, startDate, endDate)).mapTo[
      PermissionGroupHasPermissionRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(dictPermissionGroupId), Rep.Some(dictPermissionId), startDate, endDate)).shaped.<>(
        { r =>
          import r._;
          _1.map(_ => (PermissionGroupHasPermissionRow.apply _).tupled((_1.get, _2.get, _3, _4)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column dict_permission_group_id SqlType(uuid) */
    val dictPermissionGroupId: Rep[java.util.UUID] =
      column[java.util.UUID]("dict_permission_group_id")

    /** Database column dict_permission_id SqlType(uuid) */
    val dictPermissionId: Rep[java.util.UUID] = column[java.util.UUID]("dict_permission_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /**
     * Primary key of PermissionGroupHasPermission (database name
     * pk_permission_group_has_permission)
     */
    val pk =
      primaryKey("pk_permission_group_has_permission", (dictPermissionGroupId, dictPermissionId))

    /**
     * Foreign key referencing DictPermission (database name
     * fk_permission_group_has_permission_dict_permission)
     */
    lazy val dictPermissionFk = foreignKey(
      "fk_permission_group_has_permission_dict_permission",
      dictPermissionId,
      DictPermission,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /**
     * Foreign key referencing DictPermissionGroup (database name
     * fk_permission_group_has_permission_dict_permission_group)
     */
    lazy val dictPermissionGroupFk = foreignKey(
      "fk_permission_group_has_permission_dict_permission_group",
      dictPermissionGroupId,
      DictPermissionGroup,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table PermissionGroupHasPermission */
  lazy val PermissionGroupHasPermission =
    new TableQuery(tag => new PermissionGroupHasPermission(tag))

  /**
   * Entity class storing rows of table Person
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param title
   *   Database column title SqlType(varchar), Default(None)
   * @param firstName
   *   Database column first_name SqlType(varchar), Default(None)
   * @param lastName
   *   Database column last_name SqlType(varchar), Default(None)
   * @param middleName
   *   Database column middle_name SqlType(varchar), Default(None)
   * @param dateOfBirth
   *   Database column date_of_birth SqlType(date), Default(None)
   * @param credentials
   *   Database column credentials SqlType(varchar), Default(None)
   * @param dictGenderId
   *   Database column dict_gender_id SqlType(uuid), Default(None)
   * @param suffix
   *   Database column suffix SqlType(varchar), Default(None)
   * @param dictEducationLevelId
   *   Database column dict_education_level_id SqlType(uuid), Default(None)
   * @param personImage
   *   Database column person_image SqlType(varchar), Default(None)
   * @param dictEthnicityId
   *   Database column dict_ethnicity_id SqlType(uuid), Default(None)
   * @param dictRaceId
   *   Database column dict_race_id SqlType(uuid), Default(None)
   * @param dictMaritalStatusId
   *   Database column dict_marital_status_id SqlType(uuid), Default(None)
   */
  case class PersonRow(
    id: java.util.UUID,
    title: Option[String] = None,
    firstName: Option[String] = None,
    lastName: Option[String] = None,
    middleName: Option[String] = None,
    dateOfBirth: Option[java.sql.Date] = None,
    credentials: Option[String] = None,
    dictGenderId: Option[java.util.UUID] = None,
    suffix: Option[String] = None,
    dictEducationLevelId: Option[java.util.UUID] = None,
    personImage: Option[String] = None,
    dictEthnicityId: Option[java.util.UUID] = None,
    dictRaceId: Option[java.util.UUID] = None,
    dictMaritalStatusId: Option[java.util.UUID] = None,
  )

  /** GetResult implicit for fetching PersonRow objects using plain SQL queries */
  implicit def GetResultPersonRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[String]],
    e2: GR[Option[java.sql.Date]],
    e3: GR[Option[java.util.UUID]],
  ): GR[PersonRow] = GR {
    prs =>
      import prs._
      (PersonRow.apply _).tupled((
        <<[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.sql.Date],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
      ))
  }

  /**
   * Table description of table person. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Person(_tableTag: Tag) extends profile.api.Table[PersonRow](_tableTag, "person") {

    def * = (
      (
        id,
        title,
        firstName,
        lastName,
        middleName,
        dateOfBirth,
        credentials,
        dictGenderId,
        suffix,
        dictEducationLevelId,
        personImage,
        dictEthnicityId,
        dictRaceId,
        dictMaritalStatusId,
      ),
    ).mapTo[PersonRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        title,
        firstName,
        lastName,
        middleName,
        dateOfBirth,
        credentials,
        dictGenderId,
        suffix,
        dictEducationLevelId,
        personImage,
        dictEthnicityId,
        dictRaceId,
        dictMaritalStatusId,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (PersonRow.apply _).tupled((
            _1.get,
            _2,
            _3,
            _4,
            _5,
            _6,
            _7,
            _8,
            _9,
            _10,
            _11,
            _12,
            _13,
            _14,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column title SqlType(varchar), Default(None) */
    val title: Rep[Option[String]] = column[Option[String]]("title", O.Default(None))

    /** Database column first_name SqlType(varchar), Default(None) */
    val firstName: Rep[Option[String]] = column[Option[String]]("first_name", O.Default(None))

    /** Database column last_name SqlType(varchar), Default(None) */
    val lastName: Rep[Option[String]] = column[Option[String]]("last_name", O.Default(None))

    /** Database column middle_name SqlType(varchar), Default(None) */
    val middleName: Rep[Option[String]] = column[Option[String]]("middle_name", O.Default(None))

    /** Database column date_of_birth SqlType(date), Default(None) */
    val dateOfBirth: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("date_of_birth", O.Default(None))

    /** Database column credentials SqlType(varchar), Default(None) */
    val credentials: Rep[Option[String]] = column[Option[String]]("credentials", O.Default(None))

    /** Database column dict_gender_id SqlType(uuid), Default(None) */
    val dictGenderId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_gender_id", O.Default(None))

    /** Database column suffix SqlType(varchar), Default(None) */
    val suffix: Rep[Option[String]] = column[Option[String]]("suffix", O.Default(None))

    /** Database column dict_education_level_id SqlType(uuid), Default(None) */
    val dictEducationLevelId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_education_level_id", O.Default(None))

    /** Database column person_image SqlType(varchar), Default(None) */
    val personImage: Rep[Option[String]] = column[Option[String]]("person_image", O.Default(None))

    /** Database column dict_ethnicity_id SqlType(uuid), Default(None) */
    val dictEthnicityId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_ethnicity_id", O.Default(None))

    /** Database column dict_race_id SqlType(uuid), Default(None) */
    val dictRaceId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_race_id", O.Default(None))

    /** Database column dict_marital_status_id SqlType(uuid), Default(None) */
    val dictMaritalStatusId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_marital_status_id", O.Default(None))

    /** Foreign key referencing DictGender (database name fk_person_dict_gender) */
    lazy val dictGenderFk = foreignKey("fk_person_dict_gender", dictGenderId, DictGender)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Person */
  lazy val Person = new TableQuery(tag => new Person(tag))

  /**
   * Entity class storing rows of table PersonHasContactAddress
   * @param personId
   *   Database column person_id SqlType(uuid)
   * @param contactAddressId
   *   Database column contact_address_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   */
  case class PersonHasContactAddressRow(
    personId: java.util.UUID,
    contactAddressId: java.util.UUID,
    startDate: java.sql.Timestamp,
    endDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching PersonHasContactAddressRow objects using plain SQL queries */
  implicit def GetResultPersonHasContactAddressRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Option[java.sql.Timestamp]],
  ): GR[PersonHasContactAddressRow] = GR {
    prs =>
      import prs._
      (PersonHasContactAddressRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table person_has_contact_address. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class PersonHasContactAddress(_tableTag: Tag)
      extends profile.api.Table[PersonHasContactAddressRow](
        _tableTag,
        "person_has_contact_address",
      ) {
    def * = ((personId, contactAddressId, startDate, endDate)).mapTo[PersonHasContactAddressRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(personId), Rep.Some(contactAddressId), Rep.Some(startDate), endDate)).shaped.<>(
        { r =>
          import r._;
          _1.map(_ => (PersonHasContactAddressRow.apply _).tupled((_1.get, _2.get, _3.get, _4)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column person_id SqlType(uuid) */
    val personId: Rep[java.util.UUID] = column[java.util.UUID]("person_id")

    /** Database column contact_address_id SqlType(uuid) */
    val contactAddressId: Rep[java.util.UUID] = column[java.util.UUID]("contact_address_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Primary key of PersonHasContactAddress (database name pk_person_has_address) */
    val pk = primaryKey("pk_person_has_address", (personId, contactAddressId, startDate))

    /** Foreign key referencing ContactAddress (database name fk_person_has_address_address_id) */
    lazy val contactAddressFk = foreignKey(
      "fk_person_has_address_address_id",
      contactAddressId,
      ContactAddress,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Person (database name fk_person_has_address_person_id) */
    lazy val personFk = foreignKey("fk_person_has_address_person_id", personId, Person)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table PersonHasContactAddress */
  lazy val PersonHasContactAddress = new TableQuery(tag => new PersonHasContactAddress(tag))

  /**
   * Entity class storing rows of table PersonHasContactEmail
   * @param personId
   *   Database column person_id SqlType(uuid)
   * @param contactEmailId
   *   Database column contact_email_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   */
  case class PersonHasContactEmailRow(
    personId: java.util.UUID,
    contactEmailId: java.util.UUID,
    startDate: java.sql.Timestamp,
    endDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching PersonHasContactEmailRow objects using plain SQL queries */
  implicit def GetResultPersonHasContactEmailRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Option[java.sql.Timestamp]],
  ): GR[PersonHasContactEmailRow] = GR {
    prs =>
      import prs._
      (PersonHasContactEmailRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table person_has_contact_email. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class PersonHasContactEmail(_tableTag: Tag)
      extends profile.api.Table[PersonHasContactEmailRow](_tableTag, "person_has_contact_email") {
    def * = ((personId, contactEmailId, startDate, endDate)).mapTo[PersonHasContactEmailRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(personId), Rep.Some(contactEmailId), Rep.Some(startDate), endDate)).shaped.<>(
        { r =>
          import r._;
          _1.map(_ => (PersonHasContactEmailRow.apply _).tupled((_1.get, _2.get, _3.get, _4)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column person_id SqlType(uuid) */
    val personId: Rep[java.util.UUID] = column[java.util.UUID]("person_id")

    /** Database column contact_email_id SqlType(uuid) */
    val contactEmailId: Rep[java.util.UUID] = column[java.util.UUID]("contact_email_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Primary key of PersonHasContactEmail (database name pk_person_has_contact_email) */
    val pk = primaryKey("pk_person_has_contact_email", (personId, contactEmailId, startDate))

    /**
     * Foreign key referencing ContactEmail (database name
     * fk_person_has_contact_email_contact_email_id)
     */
    lazy val contactEmailFk = foreignKey(
      "fk_person_has_contact_email_contact_email_id",
      contactEmailId,
      ContactEmail,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Person (database name fk_person_has_contact_email_person_id) */
    lazy val personFk = foreignKey("fk_person_has_contact_email_person_id", personId, Person)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table PersonHasContactEmail */
  lazy val PersonHasContactEmail = new TableQuery(tag => new PersonHasContactEmail(tag))

  /**
   * Entity class storing rows of table PersonHasContactPhone
   * @param personId
   *   Database column person_id SqlType(uuid)
   * @param contactPhoneId
   *   Database column contact_phone_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   */
  case class PersonHasContactPhoneRow(
    personId: java.util.UUID,
    contactPhoneId: java.util.UUID,
    startDate: java.sql.Timestamp,
    endDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching PersonHasContactPhoneRow objects using plain SQL queries */
  implicit def GetResultPersonHasContactPhoneRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Option[java.sql.Timestamp]],
  ): GR[PersonHasContactPhoneRow] = GR {
    prs =>
      import prs._
      (PersonHasContactPhoneRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table person_has_contact_phone. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class PersonHasContactPhone(_tableTag: Tag)
      extends profile.api.Table[PersonHasContactPhoneRow](_tableTag, "person_has_contact_phone") {
    def * = ((personId, contactPhoneId, startDate, endDate)).mapTo[PersonHasContactPhoneRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(personId), Rep.Some(contactPhoneId), Rep.Some(startDate), endDate)).shaped.<>(
        { r =>
          import r._;
          _1.map(_ => (PersonHasContactPhoneRow.apply _).tupled((_1.get, _2.get, _3.get, _4)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column person_id SqlType(uuid) */
    val personId: Rep[java.util.UUID] = column[java.util.UUID]("person_id")

    /** Database column contact_phone_id SqlType(uuid) */
    val contactPhoneId: Rep[java.util.UUID] = column[java.util.UUID]("contact_phone_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Primary key of PersonHasContactPhone (database name pk_person_has_contact_phone) */
    val pk = primaryKey("pk_person_has_contact_phone", (personId, contactPhoneId, startDate))

    /**
     * Foreign key referencing ContactPhone (database name
     * fk_person_has_contact_phone_contact_phone_id)
     */
    lazy val contactPhoneFk = foreignKey(
      "fk_person_has_contact_phone_contact_phone_id",
      contactPhoneId,
      ContactPhone,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Person (database name fk_person_has_contact_phone_person_id) */
    lazy val personFk = foreignKey("fk_person_has_contact_phone_person_id", personId, Person)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table PersonHasContactPhone */
  lazy val PersonHasContactPhone = new TableQuery(tag => new PersonHasContactPhone(tag))

  /**
   * Entity class storing rows of table Proposals
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param meetingId
   *   Database column meeting_id SqlType(uuid), Default(None)
   * @param title
   *   Database column title SqlType(varchar), Length(255,true)
   * @param createdBy
   *   Database column created_by SqlType(uuid), Default(None)
   * @param description
   *   Database column description SqlType(text), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   */
  case class ProposalsRow(
    id: java.util.UUID,
    meetingId: Option[java.util.UUID] = None,
    title: String,
    createdBy: Option[java.util.UUID] = None,
    description: Option[String] = None,
    createdDate: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching ProposalsRow objects using plain SQL queries */
  implicit def GetResultProposalsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.util.UUID]],
    e2: GR[String],
    e3: GR[Option[String]],
    e4: GR[java.sql.Timestamp],
  ): GR[ProposalsRow] = GR {
    prs =>
      import prs._
      (ProposalsRow.apply _).tupled((
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<[String],
        <<?[java.util.UUID],
        <<?[String],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table proposals. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Proposals(_tableTag: Tag) extends profile.api.Table[ProposalsRow](_tableTag, "proposals") {
    def * = ((id, meetingId, title, createdBy, description, createdDate)).mapTo[ProposalsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        meetingId,
        Rep.Some(title),
        createdBy,
        description,
        Rep.Some(createdDate),
      ),
    ).shaped.<>(
      { r =>
        import r._; _1.map(_ => (ProposalsRow.apply _).tupled((_1.get, _2, _3.get, _4, _5, _6.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column meeting_id SqlType(uuid), Default(None) */
    val meetingId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("meeting_id", O.Default(None))

    /** Database column title SqlType(varchar), Length(255,true) */
    val title: Rep[String] = column[String]("title", O.Length(255, varying = true))

    /** Database column created_by SqlType(uuid), Default(None) */
    val createdBy: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("created_by", O.Default(None))

    /** Database column description SqlType(text), Default(None) */
    val description: Rep[Option[String]] = column[Option[String]]("description", O.Default(None))

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Foreign key referencing Schedulers (database name proposals_meeting_id_fkey) */
    lazy val schedulersFk = foreignKey("proposals_meeting_id_fkey", meetingId, Schedulers)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.Cascade,
    )

    /** Foreign key referencing UserRole (database name proposals_created_by_fkey) */
    lazy val userRoleFk = foreignKey("proposals_created_by_fkey", createdBy, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Proposals */
  lazy val Proposals = new TableQuery(tag => new Proposals(tag))

  /**
   * Entity class storing rows of table ProposalsComments
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param proposalId
   *   Database column proposal_id SqlType(uuid), Default(None)
   * @param content
   *   Database column content SqlType(text)
   * @param commentedBy
   *   Database column commented_by SqlType(uuid), Default(None)
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class ProposalsCommentsRow(
    id: java.util.UUID,
    proposalId: Option[java.util.UUID] = None,
    content: String,
    commentedBy: Option[java.util.UUID] = None,
    createdAt: Option[java.sql.Timestamp],
  )

  /** GetResult implicit for fetching ProposalsCommentsRow objects using plain SQL queries */
  implicit def GetResultProposalsCommentsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.util.UUID]],
    e2: GR[String],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[ProposalsCommentsRow] = GR {
    prs =>
      import prs._
      (ProposalsCommentsRow.apply _).tupled((
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<[String],
        <<?[java.util.UUID],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table proposals_comments. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class ProposalsComments(_tableTag: Tag)
      extends profile.api.Table[ProposalsCommentsRow](_tableTag, "proposals_comments") {
    def * = ((id, proposalId, content, commentedBy, createdAt)).mapTo[ProposalsCommentsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), proposalId, Rep.Some(content), commentedBy, createdAt)).shaped.<>(
      { r =>
        import r._; _1.map(_ => (ProposalsCommentsRow.apply _).tupled((_1.get, _2, _3.get, _4, _5)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column proposal_id SqlType(uuid), Default(None) */
    val proposalId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("proposal_id", O.Default(None))

    /** Database column content SqlType(text) */
    val content: Rep[String] = column[String]("content")

    /** Database column commented_by SqlType(uuid), Default(None) */
    val commentedBy: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("commented_by", O.Default(None))

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_at")

    /** Foreign key referencing Proposals (database name proposals_comments_proposal_id_fkey) */
    lazy val proposalsFk = foreignKey("proposals_comments_proposal_id_fkey", proposalId, Proposals)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.Cascade,
    )

    /** Foreign key referencing UserRole (database name proposals_comments_commented_by_fkey) */
    lazy val userRoleFk = foreignKey("proposals_comments_commented_by_fkey", commentedBy, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table ProposalsComments */
  lazy val ProposalsComments = new TableQuery(tag => new ProposalsComments(tag))

  /**
   * Entity class storing rows of table ProposalsRatings
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param proposalId
   *   Database column proposal_id SqlType(uuid), Default(None)
   * @param score
   *   Database column score SqlType(int4), Default(None)
   * @param ratedBy
   *   Database column rated_by SqlType(uuid), Default(None)
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class ProposalsRatingsRow(
    id: java.util.UUID,
    proposalId: Option[java.util.UUID] = None,
    score: Option[Int] = None,
    ratedBy: Option[java.util.UUID] = None,
    createdAt: Option[java.sql.Timestamp],
  )

  /** GetResult implicit for fetching ProposalsRatingsRow objects using plain SQL queries */
  implicit def GetResultProposalsRatingsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.util.UUID]],
    e2: GR[Option[Int]],
    e3: GR[Option[java.sql.Timestamp]],
  ): GR[ProposalsRatingsRow] = GR {
    prs =>
      import prs._
      (ProposalsRatingsRow.apply _).tupled((
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<?[Int],
        <<?[java.util.UUID],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table proposals_ratings. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class ProposalsRatings(_tableTag: Tag)
      extends profile.api.Table[ProposalsRatingsRow](_tableTag, "proposals_ratings") {
    def * = ((id, proposalId, score, ratedBy, createdAt)).mapTo[ProposalsRatingsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), proposalId, score, ratedBy, createdAt)).shaped.<>(
      { r =>
        import r._; _1.map(_ => (ProposalsRatingsRow.apply _).tupled((_1.get, _2, _3, _4, _5)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column proposal_id SqlType(uuid), Default(None) */
    val proposalId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("proposal_id", O.Default(None))

    /** Database column score SqlType(int4), Default(None) */
    val score: Rep[Option[Int]] = column[Option[Int]]("score", O.Default(None))

    /** Database column rated_by SqlType(uuid), Default(None) */
    val ratedBy: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("rated_by", O.Default(None))

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_at")

    /** Foreign key referencing Proposals (database name proposals_ratings_proposal_id_fkey) */
    lazy val proposalsFk = foreignKey("proposals_ratings_proposal_id_fkey", proposalId, Proposals)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.Cascade,
    )

    /** Foreign key referencing UserRole (database name proposals_ratings_rated_by_fkey) */
    lazy val userRoleFk = foreignKey("proposals_ratings_rated_by_fkey", ratedBy, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Uniqueness Index over (proposalId,ratedBy) (database name unique_rating_per_user) */
    val index1 = index("unique_rating_per_user", (proposalId, ratedBy), unique = true)
  }

  /** Collection-like TableQuery object for table ProposalsRatings */
  lazy val ProposalsRatings = new TableQuery(tag => new ProposalsRatings(tag))

  /**
   * Entity class storing rows of table RouteHasPermission
   * @param route
   *   Database column route SqlType(varchar)
   * @param dictPermissionId
   *   Database column dict_permission_id SqlType(uuid)
   */
  case class RouteHasPermissionRow(route: String, dictPermissionId: java.util.UUID)

  /** GetResult implicit for fetching RouteHasPermissionRow objects using plain SQL queries */
  implicit def GetResultRouteHasPermissionRow(implicit
    e0: GR[String],
    e1: GR[java.util.UUID],
  ): GR[RouteHasPermissionRow] = GR {
    prs =>
      import prs._
      (RouteHasPermissionRow.apply _).tupled((<<[String], <<[java.util.UUID]))
  }

  /**
   * Table description of table route_has_permission. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class RouteHasPermission(_tableTag: Tag)
      extends profile.api.Table[RouteHasPermissionRow](_tableTag, "route_has_permission") {
    def * = ((route, dictPermissionId)).mapTo[RouteHasPermissionRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(route), Rep.Some(dictPermissionId))).shaped.<>(
      { r =>
        import r._; _1.map(_ => (RouteHasPermissionRow.apply _).tupled((_1.get, _2.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column route SqlType(varchar) */
    val route: Rep[String] = column[String]("route")

    /** Database column dict_permission_id SqlType(uuid) */
    val dictPermissionId: Rep[java.util.UUID] = column[java.util.UUID]("dict_permission_id")

    /**
     * Foreign key referencing DictPermission (database name
     * fk_route_has_permission_dict_permission)
     */
    lazy val dictPermissionFk = foreignKey(
      "fk_route_has_permission_dict_permission",
      dictPermissionId,
      DictPermission,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table RouteHasPermission */
  lazy val RouteHasPermission = new TableQuery(tag => new RouteHasPermission(tag))

  /**
   * Entity class storing rows of table Schedulers
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param name
   *   Database column name SqlType(varchar), Length(255,true)
   * @param description
   *   Database column description SqlType(text), Default(None)
   * @param createdBy
   *   Database column created_by SqlType(uuid), Default(None)
   * @param meetingTypeId
   *   Database column meeting_type_id SqlType(uuid)
   * @param recurrenceRule
   *   Database column recurrence_rule SqlType(text)
   * @param recurrenceStart
   *   Database column recurrence_start SqlType(timestamp), Default(None)
   * @param recurrenceEnd
   *   Database column recurrence_end SqlType(timestamp), Default(None)
   * @param startDateTime
   *   Database column start_date_time SqlType(timestamp)
   * @param endDateTime
   *   Database column end_date_time SqlType(timestamp)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   */
  case class SchedulersRow(
    id: java.util.UUID,
    name: String,
    description: Option[String] = None,
    createdBy: Option[java.util.UUID] = None,
    meetingTypeId: java.util.UUID,
    recurrenceRule: String,
    recurrenceStart: Option[java.sql.Timestamp] = None,
    recurrenceEnd: Option[java.sql.Timestamp] = None,
    startDateTime: java.sql.Timestamp,
    endDateTime: java.sql.Timestamp,
    createdDate: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching SchedulersRow objects using plain SQL queries */
  implicit def GetResultSchedulersRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[String]],
    e3: GR[Option[java.util.UUID]],
    e4: GR[Option[java.sql.Timestamp]],
    e5: GR[java.sql.Timestamp],
  ): GR[SchedulersRow] = GR {
    prs =>
      import prs._
      (SchedulersRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<?[String],
        <<?[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table schedulers. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Schedulers(_tableTag: Tag)
      extends profile.api.Table[SchedulersRow](_tableTag, "schedulers") {

    def * = (
      (
        id,
        name,
        description,
        createdBy,
        meetingTypeId,
        recurrenceRule,
        recurrenceStart,
        recurrenceEnd,
        startDateTime,
        endDateTime,
        createdDate,
      ),
    ).mapTo[SchedulersRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(name),
        description,
        createdBy,
        Rep.Some(meetingTypeId),
        Rep.Some(recurrenceRule),
        recurrenceStart,
        recurrenceEnd,
        Rep.Some(startDateTime),
        Rep.Some(endDateTime),
        Rep.Some(createdDate),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (SchedulersRow.apply _).tupled((
            _1.get,
            _2.get,
            _3,
            _4,
            _5.get,
            _6.get,
            _7,
            _8,
            _9.get,
            _10.get,
            _11.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column name SqlType(varchar), Length(255,true) */
    val name: Rep[String] = column[String]("name", O.Length(255, varying = true))

    /** Database column description SqlType(text), Default(None) */
    val description: Rep[Option[String]] = column[Option[String]]("description", O.Default(None))

    /** Database column created_by SqlType(uuid), Default(None) */
    val createdBy: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("created_by", O.Default(None))

    /** Database column meeting_type_id SqlType(uuid) */
    val meetingTypeId: Rep[java.util.UUID] = column[java.util.UUID]("meeting_type_id")

    /** Database column recurrence_rule SqlType(text) */
    val recurrenceRule: Rep[String] = column[String]("recurrence_rule")

    /** Database column recurrence_start SqlType(timestamp), Default(None) */
    val recurrenceStart: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("recurrence_start", O.Default(None))

    /** Database column recurrence_end SqlType(timestamp), Default(None) */
    val recurrenceEnd: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("recurrence_end", O.Default(None))

    /** Database column start_date_time SqlType(timestamp) */
    val startDateTime: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date_time")

    /** Database column end_date_time SqlType(timestamp) */
    val endDateTime: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("end_date_time")

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Foreign key referencing DictMeetingType (database name schedulers_meeting_type_id_fkey) */
    lazy val dictMeetingTypeFk = foreignKey(
      "schedulers_meeting_type_id_fkey",
      meetingTypeId,
      DictMeetingType,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing UserRole (database name schedulers_created_by_fkey) */
    lazy val userRoleFk = foreignKey("schedulers_created_by_fkey", createdBy, UserRole)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Schedulers */
  lazy val Schedulers = new TableQuery(tag => new Schedulers(tag))

  /**
   * Entity class storing rows of table SessionAudit
   * @param sessionId
   *   Database column session_id SqlType(uuid)
   * @param tenantId
   *   Database column tenant_id SqlType(uuid)
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid)
   * @param route
   *   Database column route SqlType(varchar), Default(None)
   * @param requestDate
   *   Database column request_date SqlType(timestamp)
   * @param request
   *   Database column request SqlType(jsonb), Default(None)
   */
  case class SessionAuditRow(
    sessionId: java.util.UUID,
    tenantId: java.util.UUID,
    userRoleId: java.util.UUID,
    route: Option[String] = None,
    requestDate: java.sql.Timestamp,
    request: Option[io.circe.Json] = None,
  )

  /** GetResult implicit for fetching SessionAuditRow objects using plain SQL queries */
  implicit def GetResultSessionAuditRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[String]],
    e2: GR[java.sql.Timestamp],
    e3: GR[Option[io.circe.Json]],
  ): GR[SessionAuditRow] = GR {
    prs =>
      import prs._
      (SessionAuditRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[String],
        <<[java.sql.Timestamp],
        <<?[io.circe.Json],
      ))
  }

  /**
   * Table description of table session_audit. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class SessionAudit(_tableTag: Tag)
      extends profile.api.Table[SessionAuditRow](_tableTag, "session_audit") {
    def * = ((sessionId, tenantId, userRoleId, route, requestDate, request)).mapTo[SessionAuditRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(sessionId),
        Rep.Some(tenantId),
        Rep.Some(userRoleId),
        route,
        Rep.Some(requestDate),
        request,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ => (SessionAuditRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5.get, _6)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column session_id SqlType(uuid) */
    val sessionId: Rep[java.util.UUID] = column[java.util.UUID]("session_id")

    /** Database column tenant_id SqlType(uuid) */
    val tenantId: Rep[java.util.UUID] = column[java.util.UUID]("tenant_id")

    /** Database column user_role_id SqlType(uuid) */
    val userRoleId: Rep[java.util.UUID] = column[java.util.UUID]("user_role_id")

    /** Database column route SqlType(varchar), Default(None) */
    val route: Rep[Option[String]] = column[Option[String]]("route", O.Default(None))

    /** Database column request_date SqlType(timestamp) */
    val requestDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("request_date")

    /** Database column request SqlType(jsonb), Default(None) */
    val request: Rep[Option[io.circe.Json]] =
      column[Option[io.circe.Json]]("request", O.Default(None))

    /** Foreign key referencing Tenant (database name session_audit_tenant_id_fkey) */
    lazy val tenantFk = foreignKey("session_audit_tenant_id_fkey", tenantId, Tenant)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRoleSession (database name session_audit_session_id_fkey) */
    lazy val userRoleSessionFk = foreignKey(
      "session_audit_session_id_fkey",
      sessionId,
      UserRoleSession,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Users (database name session_audit_user_role_id_fkey) */
    lazy val usersFk = foreignKey("session_audit_user_role_id_fkey", userRoleId, Users)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table SessionAudit */
  lazy val SessionAudit = new TableQuery(tag => new SessionAudit(tag))

  /**
   * Entity class storing rows of table Society
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param title
   *   Database column title SqlType(varchar)
   * @param dateOfRegistration
   *   Database column date_of_registration SqlType(timestamp)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   */
  case class SocietyRow(
    id: java.util.UUID,
    title: String,
    dateOfRegistration: java.sql.Timestamp,
    active: Boolean = true,
  )

  /** GetResult implicit for fetching SocietyRow objects using plain SQL queries */
  implicit def GetResultSocietyRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[java.sql.Timestamp],
    e3: GR[Boolean],
  ): GR[SocietyRow] = GR {
    prs =>
      import prs._
      (SocietyRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[java.sql.Timestamp],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table society. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Society(_tableTag: Tag) extends profile.api.Table[SocietyRow](_tableTag, "society") {
    def * = ((id, title, dateOfRegistration, active)).mapTo[SocietyRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(id), Rep.Some(title), Rep.Some(dateOfRegistration), Rep.Some(active))).shaped.<>(
        { r =>
          import r._; _1.map(_ => (SocietyRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column title SqlType(varchar) */
    val title: Rep[String] = column[String]("title")

    /** Database column date_of_registration SqlType(timestamp) */
    val dateOfRegistration: Rep[java.sql.Timestamp] =
      column[java.sql.Timestamp]("date_of_registration")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
  }

  /** Collection-like TableQuery object for table Society */
  lazy val Society = new TableQuery(tag => new Society(tag))

  /**
   * Entity class storing rows of table SocietyBankAccount
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param bankName
   *   Database column bank_name SqlType(varchar)
   * @param accountNumberEncrypted
   *   Database column account_number_encrypted SqlType(bytea)
   * @param ifscEncrypted
   *   Database column ifsc_encrypted SqlType(bytea)
   * @param addedBy
   *   Database column added_by SqlType(uuid)
   * @param updatedBy
   *   Database column updated_by SqlType(uuid)
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   * @param updatedAt
   *   Database column updated_at SqlType(timestamp)
   */
  case class SocietyBankAccountRow(
    id: java.util.UUID,
    bankName: String,
    accountNumberEncrypted: Array[Byte],
    ifscEncrypted: Array[Byte],
    addedBy: java.util.UUID,
    updatedBy: java.util.UUID,
    createdAt: java.sql.Timestamp,
    updatedAt: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching SocietyBankAccountRow objects using plain SQL queries */
  implicit def GetResultSocietyBankAccountRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Array[Byte]],
    e3: GR[java.sql.Timestamp],
  ): GR[SocietyBankAccountRow] = GR {
    prs =>
      import prs._
      (SocietyBankAccountRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[Array[Byte]],
        <<[Array[Byte]],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table society_bank_account. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class SocietyBankAccount(_tableTag: Tag)
      extends profile.api.Table[SocietyBankAccountRow](_tableTag, "society_bank_account") {

    def * = (
      (
        id,
        bankName,
        accountNumberEncrypted,
        ifscEncrypted,
        addedBy,
        updatedBy,
        createdAt,
        updatedAt,
      ),
    ).mapTo[SocietyBankAccountRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(bankName),
        Rep.Some(accountNumberEncrypted),
        Rep.Some(ifscEncrypted),
        Rep.Some(addedBy),
        Rep.Some(updatedBy),
        Rep.Some(createdAt),
        Rep.Some(updatedAt),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (SocietyBankAccountRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
            _8.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column bank_name SqlType(varchar) */
    val bankName: Rep[String] = column[String]("bank_name")

    /** Database column account_number_encrypted SqlType(bytea) */
    val accountNumberEncrypted: Rep[Array[Byte]] = column[Array[Byte]]("account_number_encrypted")

    /** Database column ifsc_encrypted SqlType(bytea) */
    val ifscEncrypted: Rep[Array[Byte]] = column[Array[Byte]]("ifsc_encrypted")

    /** Database column added_by SqlType(uuid) */
    val addedBy: Rep[java.util.UUID] = column[java.util.UUID]("added_by")

    /** Database column updated_by SqlType(uuid) */
    val updatedBy: Rep[java.util.UUID] = column[java.util.UUID]("updated_by")

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Database column updated_at SqlType(timestamp) */
    val updatedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_at")

    /** Foreign key referencing UserRole (database name society_bank_account_added_by_fkey) */
    lazy val userRoleFk1 = foreignKey("society_bank_account_added_by_fkey", addedBy, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name society_bank_account_updated_by_fkey) */
    lazy val userRoleFk2 = foreignKey("society_bank_account_updated_by_fkey", updatedBy, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table SocietyBankAccount */
  lazy val SocietyBankAccount = new TableQuery(tag => new SocietyBankAccount(tag))

  /**
   * Entity class storing rows of table SocietyHasContactAddress
   * @param societyId
   *   Database column society_id SqlType(uuid)
   * @param contactAddressId
   *   Database column contact_address_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   */
  case class SocietyHasContactAddressRow(
    societyId: java.util.UUID,
    contactAddressId: java.util.UUID,
    startDate: java.sql.Timestamp,
    endDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching SocietyHasContactAddressRow objects using plain SQL queries */
  implicit def GetResultSocietyHasContactAddressRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Option[java.sql.Timestamp]],
  ): GR[SocietyHasContactAddressRow] = GR {
    prs =>
      import prs._
      (SocietyHasContactAddressRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table society_has_contact_address. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class SocietyHasContactAddress(_tableTag: Tag)
      extends profile.api.Table[SocietyHasContactAddressRow](
        _tableTag,
        "society_has_contact_address",
      ) {
    def * = ((societyId, contactAddressId, startDate, endDate)).mapTo[SocietyHasContactAddressRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(societyId), Rep.Some(contactAddressId), Rep.Some(startDate), endDate)).shaped.<>(
        { r =>
          import r._;
          _1.map(_ => (SocietyHasContactAddressRow.apply _).tupled((_1.get, _2.get, _3.get, _4)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column society_id SqlType(uuid) */
    val societyId: Rep[java.util.UUID] = column[java.util.UUID]("society_id")

    /** Database column contact_address_id SqlType(uuid) */
    val contactAddressId: Rep[java.util.UUID] = column[java.util.UUID]("contact_address_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Primary key of SocietyHasContactAddress (database name pk_society_has_address) */
    val pk = primaryKey("pk_society_has_address", (societyId, contactAddressId, startDate))

    /** Foreign key referencing ContactAddress (database name fk_society_has_address_address_id) */
    lazy val contactAddressFk = foreignKey(
      "fk_society_has_address_address_id",
      contactAddressId,
      ContactAddress,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Society (database name fk_society_has_contact_address_society_id) */
    lazy val societyFk = foreignKey(
      "fk_society_has_contact_address_society_id",
      societyId,
      Society,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table SocietyHasContactAddress */
  lazy val SocietyHasContactAddress = new TableQuery(tag => new SocietyHasContactAddress(tag))

  /**
   * Entity class storing rows of table SocietyHasContactEmail
   * @param societyId
   *   Database column society_id SqlType(uuid)
   * @param contactEmailId
   *   Database column contact_email_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   */
  case class SocietyHasContactEmailRow(
    societyId: java.util.UUID,
    contactEmailId: java.util.UUID,
    startDate: java.sql.Timestamp,
    endDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching SocietyHasContactEmailRow objects using plain SQL queries */
  implicit def GetResultSocietyHasContactEmailRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Option[java.sql.Timestamp]],
  ): GR[SocietyHasContactEmailRow] = GR {
    prs =>
      import prs._
      (SocietyHasContactEmailRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table society_has_contact_email. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class SocietyHasContactEmail(_tableTag: Tag)
      extends profile.api.Table[SocietyHasContactEmailRow](_tableTag, "society_has_contact_email") {
    def * = ((societyId, contactEmailId, startDate, endDate)).mapTo[SocietyHasContactEmailRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(societyId), Rep.Some(contactEmailId), Rep.Some(startDate), endDate)).shaped.<>(
        { r =>
          import r._;
          _1.map(_ => (SocietyHasContactEmailRow.apply _).tupled((_1.get, _2.get, _3.get, _4)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column society_id SqlType(uuid) */
    val societyId: Rep[java.util.UUID] = column[java.util.UUID]("society_id")

    /** Database column contact_email_id SqlType(uuid) */
    val contactEmailId: Rep[java.util.UUID] = column[java.util.UUID]("contact_email_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Primary key of SocietyHasContactEmail (database name pk_society_has_contact_email) */
    val pk = primaryKey("pk_society_has_contact_email", (societyId, contactEmailId, startDate))

    /**
     * Foreign key referencing ContactEmail (database name
     * fk_society_has_contact_email_contact_email_id)
     */
    lazy val contactEmailFk = foreignKey(
      "fk_society_has_contact_email_contact_email_id",
      contactEmailId,
      ContactEmail,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Society (database name fk_society_has_contact_email_person_id) */
    lazy val societyFk = foreignKey("fk_society_has_contact_email_person_id", societyId, Society)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table SocietyHasContactEmail */
  lazy val SocietyHasContactEmail = new TableQuery(tag => new SocietyHasContactEmail(tag))

  /**
   * Entity class storing rows of table SocietyHasContactPhone
   * @param societyId
   *   Database column society_id SqlType(uuid)
   * @param contactPhoneId
   *   Database column contact_phone_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   */
  case class SocietyHasContactPhoneRow(
    societyId: java.util.UUID,
    contactPhoneId: java.util.UUID,
    startDate: java.sql.Timestamp,
    endDate: Option[java.sql.Timestamp] = None,
  )

  /** GetResult implicit for fetching SocietyHasContactPhoneRow objects using plain SQL queries */
  implicit def GetResultSocietyHasContactPhoneRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Option[java.sql.Timestamp]],
  ): GR[SocietyHasContactPhoneRow] = GR {
    prs =>
      import prs._
      (SocietyHasContactPhoneRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table society_has_contact_phone. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class SocietyHasContactPhone(_tableTag: Tag)
      extends profile.api.Table[SocietyHasContactPhoneRow](_tableTag, "society_has_contact_phone") {
    def * = ((societyId, contactPhoneId, startDate, endDate)).mapTo[SocietyHasContactPhoneRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(societyId), Rep.Some(contactPhoneId), Rep.Some(startDate), endDate)).shaped.<>(
        { r =>
          import r._;
          _1.map(_ => (SocietyHasContactPhoneRow.apply _).tupled((_1.get, _2.get, _3.get, _4)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column society_id SqlType(uuid) */
    val societyId: Rep[java.util.UUID] = column[java.util.UUID]("society_id")

    /** Database column contact_phone_id SqlType(uuid) */
    val contactPhoneId: Rep[java.util.UUID] = column[java.util.UUID]("contact_phone_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Primary key of SocietyHasContactPhone (database name pk_society_has_contact_phone) */
    val pk = primaryKey("pk_society_has_contact_phone", (societyId, contactPhoneId, startDate))

    /**
     * Foreign key referencing ContactPhone (database name
     * fk_society_has_contact_phone_contact_phone_id)
     */
    lazy val contactPhoneFk = foreignKey(
      "fk_society_has_contact_phone_contact_phone_id",
      contactPhoneId,
      ContactPhone,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing Society (database name fk_society_has_contact_phone_society_id) */
    lazy val societyFk = foreignKey("fk_society_has_contact_phone_society_id", societyId, Society)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table SocietyHasContactPhone */
  lazy val SocietyHasContactPhone = new TableQuery(tag => new SocietyHasContactPhone(tag))

  /**
   * Entity class storing rows of table SocietyHasUsers
   * @param societyId
   *   Database column society_id SqlType(uuid)
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   */
  case class SocietyHasUsersRow(
    societyId: java.util.UUID,
    userRoleId: java.util.UUID,
    createdDate: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching SocietyHasUsersRow objects using plain SQL queries */
  implicit def GetResultSocietyHasUsersRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
  ): GR[SocietyHasUsersRow] = GR {
    prs =>
      import prs._
      (SocietyHasUsersRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table society_has_users. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class SocietyHasUsers(_tableTag: Tag)
      extends profile.api.Table[SocietyHasUsersRow](_tableTag, "society_has_users") {
    def * = ((societyId, userRoleId, createdDate)).mapTo[SocietyHasUsersRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(societyId), Rep.Some(userRoleId), Rep.Some(createdDate))).shaped.<>(
      { r =>
        import r._; _1.map(_ => (SocietyHasUsersRow.apply _).tupled((_1.get, _2.get, _3.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column society_id SqlType(uuid) */
    val societyId: Rep[java.util.UUID] = column[java.util.UUID]("society_id")

    /** Database column user_role_id SqlType(uuid) */
    val userRoleId: Rep[java.util.UUID] = column[java.util.UUID]("user_role_id")

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /** Foreign key referencing Society (database name fk_society_has_society_id) */
    lazy val societyFk = foreignKey("fk_society_has_society_id", societyId, Society)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table SocietyHasUsers */
  lazy val SocietyHasUsers = new TableQuery(tag => new SocietyHasUsers(tag))

  /**
   * Entity class storing rows of table SpatialRefSys
   * @param srid
   *   Database column srid SqlType(int4), PrimaryKey
   * @param authName
   *   Database column auth_name SqlType(varchar), Length(256,true), Default(None)
   * @param authSrid
   *   Database column auth_srid SqlType(int4), Default(None)
   * @param srtext
   *   Database column srtext SqlType(varchar), Length(2048,true), Default(None)
   * @param proj4text
   *   Database column proj4text SqlType(varchar), Length(2048,true), Default(None)
   */
  case class SpatialRefSysRow(
    srid: Int,
    authName: Option[String] = None,
    authSrid: Option[Int] = None,
    srtext: Option[String] = None,
    proj4text: Option[String] = None,
  )

  /** GetResult implicit for fetching SpatialRefSysRow objects using plain SQL queries */
  implicit def GetResultSpatialRefSysRow(implicit
    e0: GR[Int],
    e1: GR[Option[String]],
    e2: GR[Option[Int]],
  ): GR[SpatialRefSysRow] = GR {
    prs =>
      import prs._
      (SpatialRefSysRow.apply _).tupled((<<[Int], <<?[String], <<?[Int], <<?[String], <<?[String]))
  }

  /**
   * Table description of table spatial_ref_sys. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class SpatialRefSys(_tableTag: Tag)
      extends profile.api.Table[SpatialRefSysRow](_tableTag, "spatial_ref_sys") {
    def * = ((srid, authName, authSrid, srtext, proj4text)).mapTo[SpatialRefSysRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(srid), authName, authSrid, srtext, proj4text)).shaped.<>(
      { r =>
        import r._; _1.map(_ => (SpatialRefSysRow.apply _).tupled((_1.get, _2, _3, _4, _5)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column srid SqlType(int4), PrimaryKey */
    val srid: Rep[Int] = column[Int]("srid", O.PrimaryKey)

    /** Database column auth_name SqlType(varchar), Length(256,true), Default(None) */
    val authName: Rep[Option[String]] =
      column[Option[String]]("auth_name", O.Length(256, varying = true), O.Default(None))

    /** Database column auth_srid SqlType(int4), Default(None) */
    val authSrid: Rep[Option[Int]] = column[Option[Int]]("auth_srid", O.Default(None))

    /** Database column srtext SqlType(varchar), Length(2048,true), Default(None) */
    val srtext: Rep[Option[String]] =
      column[Option[String]]("srtext", O.Length(2048, varying = true), O.Default(None))

    /** Database column proj4text SqlType(varchar), Length(2048,true), Default(None) */
    val proj4text: Rep[Option[String]] =
      column[Option[String]]("proj4text", O.Length(2048, varying = true), O.Default(None))
  }

  /** Collection-like TableQuery object for table SpatialRefSys */
  lazy val SpatialRefSys = new TableQuery(tag => new SpatialRefSys(tag))

  /**
   * Entity class storing rows of table Subscriptions
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param subscriptionCategory
   *   Database column subscription_category SqlType(uuid)
   * @param subscriptionType
   *   Database column subscription_type SqlType(uuid)
   * @param amount
   *   Database column amount SqlType(numeric)
   * @param active
   *   Database column active SqlType(bool), Default(true)
   * @param validStart
   *   Database column valid_start SqlType(date)
   * @param validEnd
   *   Database column valid_end SqlType(date), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp)
   */
  case class SubscriptionsRow(
    id: java.util.UUID,
    displayName: String,
    description: String,
    subscriptionCategory: java.util.UUID,
    subscriptionType: java.util.UUID,
    amount: scala.math.BigDecimal,
    active: Boolean = true,
    validStart: java.sql.Date,
    validEnd: Option[java.sql.Date] = None,
    createdDate: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching SubscriptionsRow objects using plain SQL queries */
  implicit def GetResultSubscriptionsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[scala.math.BigDecimal],
    e3: GR[Boolean],
    e4: GR[java.sql.Date],
    e5: GR[Option[java.sql.Date]],
    e6: GR[java.sql.Timestamp],
  ): GR[SubscriptionsRow] = GR {
    prs =>
      import prs._
      (SubscriptionsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[scala.math.BigDecimal],
        <<[Boolean],
        <<[java.sql.Date],
        <<?[java.sql.Date],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table subscriptions. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Subscriptions(_tableTag: Tag)
      extends profile.api.Table[SubscriptionsRow](_tableTag, "subscriptions") {

    def * = (
      (
        id,
        displayName,
        description,
        subscriptionCategory,
        subscriptionType,
        amount,
        active,
        validStart,
        validEnd,
        createdDate,
      ),
    ).mapTo[SubscriptionsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(displayName),
        Rep.Some(description),
        Rep.Some(subscriptionCategory),
        Rep.Some(subscriptionType),
        Rep.Some(amount),
        Rep.Some(active),
        Rep.Some(validStart),
        validEnd,
        Rep.Some(createdDate),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (SubscriptionsRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
            _8.get,
            _9,
            _10.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column subscription_category SqlType(uuid) */
    val subscriptionCategory: Rep[java.util.UUID] = column[java.util.UUID]("subscription_category")

    /** Database column subscription_type SqlType(uuid) */
    val subscriptionType: Rep[java.util.UUID] = column[java.util.UUID]("subscription_type")

    /** Database column amount SqlType(numeric) */
    val amount: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("amount")

    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))

    /** Database column valid_start SqlType(date) */
    val validStart: Rep[java.sql.Date] = column[java.sql.Date]("valid_start")

    /** Database column valid_end SqlType(date), Default(None) */
    val validEnd: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("valid_end", O.Default(None))

    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")

    /**
     * Foreign key referencing DictExpensesCategoryTypes (database name
     * subscriptions_subscription_category_fkey)
     */
    lazy val dictExpensesCategoryTypesFk = foreignKey(
      "subscriptions_subscription_category_fkey",
      subscriptionCategory,
      DictExpensesCategoryTypes,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /**
     * Foreign key referencing DictExpensesTypes (database name
     * subscriptions_subscription_type_fkey)
     */
    lazy val dictExpensesTypesFk = foreignKey(
      "subscriptions_subscription_type_fkey",
      subscriptionType,
      DictExpensesTypes,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table Subscriptions */
  lazy val Subscriptions = new TableQuery(tag => new Subscriptions(tag))

  /**
   * Entity class storing rows of table TaskAssignment
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param taskId
   *   Database column task_id SqlType(uuid)
   * @param userId
   *   Database column user_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   * @param dictWorkStatusId
   *   Database column dict_work_status_id SqlType(uuid)
   * @param approvedBy
   *   Database column approved_by SqlType(uuid)
   * @param blockId
   *   Database column block_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(Some(true))
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class TaskAssignmentRow(
    id: java.util.UUID,
    taskId: java.util.UUID,
    userId: java.util.UUID,
    startDate: java.sql.Timestamp,
    endDate: Option[java.sql.Timestamp] = None,
    dictWorkStatusId: java.util.UUID,
    approvedBy: java.util.UUID,
    blockId: java.util.UUID,
    active: Option[Boolean] = Some(true),
    createdAt: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching TaskAssignmentRow objects using plain SQL queries */
  implicit def GetResultTaskAssignmentRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Option[java.sql.Timestamp]],
    e3: GR[Option[Boolean]],
  ): GR[TaskAssignmentRow] = GR {
    prs =>
      import prs._
      (TaskAssignmentRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[Boolean],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table task_assignment. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class TaskAssignment(_tableTag: Tag)
      extends profile.api.Table[TaskAssignmentRow](_tableTag, "task_assignment") {

    def * = (
      (
        id,
        taskId,
        userId,
        startDate,
        endDate,
        dictWorkStatusId,
        approvedBy,
        blockId,
        active,
        createdAt,
      ),
    ).mapTo[TaskAssignmentRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(taskId),
        Rep.Some(userId),
        Rep.Some(startDate),
        endDate,
        Rep.Some(dictWorkStatusId),
        Rep.Some(approvedBy),
        Rep.Some(blockId),
        active,
        Rep.Some(createdAt),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (TaskAssignmentRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5,
            _6.get,
            _7.get,
            _8.get,
            _9,
            _10.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column task_id SqlType(uuid) */
    val taskId: Rep[java.util.UUID] = column[java.util.UUID]("task_id")

    /** Database column user_id SqlType(uuid) */
    val userId: Rep[java.util.UUID] = column[java.util.UUID]("user_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Database column dict_work_status_id SqlType(uuid) */
    val dictWorkStatusId: Rep[java.util.UUID] = column[java.util.UUID]("dict_work_status_id")

    /** Database column approved_by SqlType(uuid) */
    val approvedBy: Rep[java.util.UUID] = column[java.util.UUID]("approved_by")

    /** Database column block_id SqlType(uuid) */
    val blockId: Rep[java.util.UUID] = column[java.util.UUID]("block_id")

    /** Database column active SqlType(bool), Default(Some(true)) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(Some(true)))

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing Blocks (database name task_assignment_block_id_fkey) */
    lazy val blocksFk = foreignKey("task_assignment_block_id_fkey", blockId, Blocks)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /**
     * Foreign key referencing DictWorkStatus (database name
     * task_assignment_dict_work_status_id_fkey)
     */
    lazy val dictWorkStatusFk = foreignKey(
      "task_assignment_dict_work_status_id_fkey",
      dictWorkStatusId,
      DictWorkStatus,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing UserRole (database name task_assignment_approved_by_fkey) */
    lazy val userRoleFk3 = foreignKey("task_assignment_approved_by_fkey", approvedBy, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name task_assignment_user_id_fkey) */
    lazy val userRoleFk4 = foreignKey("task_assignment_user_id_fkey", userId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserTask (database name task_assignment_task_id_fkey) */
    lazy val userTaskFk = foreignKey("task_assignment_task_id_fkey", taskId, UserTask)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table TaskAssignment */
  lazy val TaskAssignment = new TableQuery(tag => new TaskAssignment(tag))

  /**
   * Entity class storing rows of table TaskTracking
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param taskAssignmentId
   *   Database column task_assignment_id SqlType(uuid)
   * @param userId
   *   Database column user_id SqlType(uuid)
   * @param startDate
   *   Database column start_date SqlType(timestamp)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   * @param dictWorkStatusId
   *   Database column dict_work_status_id SqlType(uuid)
   * @param dictWorkApprovalStatusId
   *   Database column dict_work_approval_status_id SqlType(uuid), Default(None)
   * @param approvedBy
   *   Database column approved_by SqlType(uuid)
   * @param blockId
   *   Database column block_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(Some(true))
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class TaskTrackingRow(
    id: java.util.UUID,
    taskAssignmentId: java.util.UUID,
    userId: java.util.UUID,
    startDate: java.sql.Timestamp,
    endDate: Option[java.sql.Timestamp] = None,
    dictWorkStatusId: java.util.UUID,
    dictWorkApprovalStatusId: Option[java.util.UUID] = None,
    approvedBy: java.util.UUID,
    blockId: java.util.UUID,
    active: Option[Boolean] = Some(true),
    createdAt: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching TaskTrackingRow objects using plain SQL queries */
  implicit def GetResultTaskTrackingRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Option[java.sql.Timestamp]],
    e3: GR[Option[java.util.UUID]],
    e4: GR[Option[Boolean]],
  ): GR[TaskTrackingRow] = GR {
    prs =>
      import prs._
      (TaskTrackingRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[Boolean],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table task_tracking. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class TaskTracking(_tableTag: Tag)
      extends profile.api.Table[TaskTrackingRow](_tableTag, "task_tracking") {

    def * = (
      (
        id,
        taskAssignmentId,
        userId,
        startDate,
        endDate,
        dictWorkStatusId,
        dictWorkApprovalStatusId,
        approvedBy,
        blockId,
        active,
        createdAt,
      ),
    ).mapTo[TaskTrackingRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(taskAssignmentId),
        Rep.Some(userId),
        Rep.Some(startDate),
        endDate,
        Rep.Some(dictWorkStatusId),
        dictWorkApprovalStatusId,
        Rep.Some(approvedBy),
        Rep.Some(blockId),
        active,
        Rep.Some(createdAt),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (TaskTrackingRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5,
            _6.get,
            _7,
            _8.get,
            _9.get,
            _10,
            _11.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column task_assignment_id SqlType(uuid) */
    val taskAssignmentId: Rep[java.util.UUID] = column[java.util.UUID]("task_assignment_id")

    /** Database column user_id SqlType(uuid) */
    val userId: Rep[java.util.UUID] = column[java.util.UUID]("user_id")

    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("start_date")

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Database column dict_work_status_id SqlType(uuid) */
    val dictWorkStatusId: Rep[java.util.UUID] = column[java.util.UUID]("dict_work_status_id")

    /** Database column dict_work_approval_status_id SqlType(uuid), Default(None) */
    val dictWorkApprovalStatusId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_work_approval_status_id", O.Default(None))

    /** Database column approved_by SqlType(uuid) */
    val approvedBy: Rep[java.util.UUID] = column[java.util.UUID]("approved_by")

    /** Database column block_id SqlType(uuid) */
    val blockId: Rep[java.util.UUID] = column[java.util.UUID]("block_id")

    /** Database column active SqlType(bool), Default(Some(true)) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(Some(true)))

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing Blocks (database name task_tracking_block_id_fkey) */
    lazy val blocksFk = foreignKey("task_tracking_block_id_fkey", blockId, Blocks)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /**
     * Foreign key referencing DictWorkApprovalStatus (database name
     * task_tracking_dict_work_approval_status_id_fkey)
     */
    lazy val dictWorkApprovalStatusFk = foreignKey(
      "task_tracking_dict_work_approval_status_id_fkey",
      dictWorkApprovalStatusId,
      DictWorkApprovalStatus,
    )(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /**
     * Foreign key referencing DictWorkStatus (database name task_tracking_dict_work_status_id_fkey)
     */
    lazy val dictWorkStatusFk = foreignKey(
      "task_tracking_dict_work_status_id_fkey",
      dictWorkStatusId,
      DictWorkStatus,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /**
     * Foreign key referencing TaskAssignment (database name task_tracking_task_assignment_id_fkey)
     */
    lazy val taskAssignmentFk = foreignKey(
      "task_tracking_task_assignment_id_fkey",
      taskAssignmentId,
      TaskAssignment,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing UserRole (database name task_tracking_approved_by_fkey) */
    lazy val userRoleFk5 = foreignKey("task_tracking_approved_by_fkey", approvedBy, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing UserRole (database name task_tracking_user_id_fkey) */
    lazy val userRoleFk6 = foreignKey("task_tracking_user_id_fkey", userId, UserRole)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table TaskTracking */
  lazy val TaskTracking = new TableQuery(tag => new TaskTracking(tag))

  /**
   * Entity class storing rows of table Tenant
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param code
   *   Database column code SqlType(varchar)
   * @param entryName
   *   Database column entry_name SqlType(varchar), Default(None)
   * @param displayName
   *   Database column display_name SqlType(varchar), Default(None)
   * @param contactAddressId
   *   Database column contact_address_id SqlType(uuid), Default(None)
   */
  case class TenantRow(
    id: java.util.UUID,
    code: String,
    entryName: Option[String] = None,
    displayName: Option[String] = None,
    contactAddressId: Option[java.util.UUID] = None,
  )

  /** GetResult implicit for fetching TenantRow objects using plain SQL queries */
  implicit def GetResultTenantRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[String]],
    e3: GR[Option[java.util.UUID]],
  ): GR[TenantRow] = GR {
    prs =>
      import prs._
      (TenantRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
      ))
  }

  /**
   * Table description of table tenant. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Tenant(_tableTag: Tag) extends profile.api.Table[TenantRow](_tableTag, "tenant") {
    def * = ((id, code, entryName, displayName, contactAddressId)).mapTo[TenantRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), entryName, displayName, contactAddressId)).shaped.<>(
      { r =>
        import r._; _1.map(_ => (TenantRow.apply _).tupled((_1.get, _2.get, _3, _4, _5)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")

    /** Database column entry_name SqlType(varchar), Default(None) */
    val entryName: Rep[Option[String]] = column[Option[String]]("entry_name", O.Default(None))

    /** Database column display_name SqlType(varchar), Default(None) */
    val displayName: Rep[Option[String]] = column[Option[String]]("display_name", O.Default(None))

    /** Database column contact_address_id SqlType(uuid), Default(None) */
    val contactAddressId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("contact_address_id", O.Default(None))

    /** Foreign key referencing ContactAddress (database name tenant_contact_address_id_fkey) */
    lazy val contactAddressFk =
      foreignKey("tenant_contact_address_id_fkey", contactAddressId, ContactAddress)(
        r => Rep.Some(r.id),
        onUpdate = ForeignKeyAction.NoAction,
        onDelete = ForeignKeyAction.NoAction,
      )

    /** Uniqueness Index over (code) (database name unq_tenant_code_type) */
    val index1 = index("unq_tenant_code_type", code, unique = true)
  }

  /** Collection-like TableQuery object for table Tenant */
  lazy val Tenant = new TableQuery(tag => new Tenant(tag))

  /**
   * Entity class storing rows of table Transaction
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param billingId
   *   Database column billing_id SqlType(uuid)
   * @param description
   *   Database column description SqlType(varchar)
   * @param received
   *   Database column received SqlType(numeric)
   * @param status
   *   Database column status SqlType(varchar)
   * @param orderId
   *   Database column order_id SqlType(varchar), Default(None)
   * @param paymentId
   *   Database column payment_id SqlType(varchar), Default(None)
   * @param paySignature
   *   Database column pay_signature SqlType(varchar), Default(None)
   * @param payoutId
   *   Database column payout_id SqlType(varchar), Default(None)
   * @param dateTime
   *   Database column date_time SqlType(timestamp)
   */
  case class TransactionRow(
    id: java.util.UUID,
    billingId: java.util.UUID,
    description: String,
    received: scala.math.BigDecimal,
    status: String,
    orderId: Option[String] = None,
    paymentId: Option[String] = None,
    paySignature: Option[String] = None,
    payoutId: Option[String] = None,
    dateTime: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching TransactionRow objects using plain SQL queries */
  implicit def GetResultTransactionRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[scala.math.BigDecimal],
    e3: GR[Option[String]],
    e4: GR[java.sql.Timestamp],
  ): GR[TransactionRow] = GR {
    prs =>
      import prs._
      (TransactionRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
        <<[scala.math.BigDecimal],
        <<[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table transaction. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Transaction(_tableTag: Tag)
      extends profile.api.Table[TransactionRow](_tableTag, "transaction") {

    def * = (
      (
        id,
        billingId,
        description,
        received,
        status,
        orderId,
        paymentId,
        paySignature,
        payoutId,
        dateTime,
      ),
    ).mapTo[TransactionRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(billingId),
        Rep.Some(description),
        Rep.Some(received),
        Rep.Some(status),
        orderId,
        paymentId,
        paySignature,
        payoutId,
        Rep.Some(dateTime),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (TransactionRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6,
            _7,
            _8,
            _9,
            _10.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column billing_id SqlType(uuid) */
    val billingId: Rep[java.util.UUID] = column[java.util.UUID]("billing_id")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column received SqlType(numeric) */
    val received: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("received")

    /** Database column status SqlType(varchar) */
    val status: Rep[String] = column[String]("status")

    /** Database column order_id SqlType(varchar), Default(None) */
    val orderId: Rep[Option[String]] = column[Option[String]]("order_id", O.Default(None))

    /** Database column payment_id SqlType(varchar), Default(None) */
    val paymentId: Rep[Option[String]] = column[Option[String]]("payment_id", O.Default(None))

    /** Database column pay_signature SqlType(varchar), Default(None) */
    val paySignature: Rep[Option[String]] = column[Option[String]]("pay_signature", O.Default(None))

    /** Database column payout_id SqlType(varchar), Default(None) */
    val payoutId: Rep[Option[String]] = column[Option[String]]("payout_id", O.Default(None))

    /** Database column date_time SqlType(timestamp) */
    val dateTime: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("date_time")

    /** Foreign key referencing Billing (database name transaction_billing_id_fkey) */
    lazy val billingFk = foreignKey("transaction_billing_id_fkey", billingId, Billing)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table Transaction */
  lazy val Transaction = new TableQuery(tag => new Transaction(tag))

  /**
   * Entity class storing rows of table UserLoginTokenSession
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param societyId
   *   Database column society_id SqlType(uuid)
   * @param contactEmailId
   *   Database column contact_email_id SqlType(uuid)
   * @param contactPhoneId
   *   Database column contact_phone_id SqlType(uuid)
   * @param dictPermissionGroupId
   *   Database column dict_permission_group_id SqlType(uuid)
   * @param sessionToken
   *   Database column session_token SqlType(varchar)
   * @param sessionExpires
   *   Database column session_expires SqlType(timestamp)
   * @param isRegistered
   *   Database column is_registered SqlType(bool), Default(None)
   * @param valid
   *   Database column valid SqlType(bool), Default(None)
   */
  case class UserLoginTokenSessionRow(
    id: java.util.UUID,
    societyId: java.util.UUID,
    contactEmailId: java.util.UUID,
    contactPhoneId: java.util.UUID,
    dictPermissionGroupId: java.util.UUID,
    sessionToken: String,
    sessionExpires: java.sql.Timestamp,
    isRegistered: Option[Boolean] = None,
    valid: Option[Boolean] = None,
  )

  /** GetResult implicit for fetching UserLoginTokenSessionRow objects using plain SQL queries */
  implicit def GetResultUserLoginTokenSessionRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[java.sql.Timestamp],
    e3: GR[Option[Boolean]],
  ): GR[UserLoginTokenSessionRow] = GR {
    prs =>
      import prs._
      (UserLoginTokenSessionRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
        <<[java.sql.Timestamp],
        <<?[Boolean],
        <<?[Boolean],
      ))
  }

  /**
   * Table description of table user_login_token_session. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class UserLoginTokenSession(_tableTag: Tag)
      extends profile.api.Table[UserLoginTokenSessionRow](_tableTag, "user_login_token_session") {

    def * = (
      (
        id,
        societyId,
        contactEmailId,
        contactPhoneId,
        dictPermissionGroupId,
        sessionToken,
        sessionExpires,
        isRegistered,
        valid,
      ),
    ).mapTo[UserLoginTokenSessionRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(societyId),
        Rep.Some(contactEmailId),
        Rep.Some(contactPhoneId),
        Rep.Some(dictPermissionGroupId),
        Rep.Some(sessionToken),
        Rep.Some(sessionExpires),
        isRegistered,
        valid,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (UserLoginTokenSessionRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
            _8,
            _9,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column society_id SqlType(uuid) */
    val societyId: Rep[java.util.UUID] = column[java.util.UUID]("society_id")

    /** Database column contact_email_id SqlType(uuid) */
    val contactEmailId: Rep[java.util.UUID] = column[java.util.UUID]("contact_email_id")

    /** Database column contact_phone_id SqlType(uuid) */
    val contactPhoneId: Rep[java.util.UUID] = column[java.util.UUID]("contact_phone_id")

    /** Database column dict_permission_group_id SqlType(uuid) */
    val dictPermissionGroupId: Rep[java.util.UUID] =
      column[java.util.UUID]("dict_permission_group_id")

    /** Database column session_token SqlType(varchar) */
    val sessionToken: Rep[String] = column[String]("session_token")

    /** Database column session_expires SqlType(timestamp) */
    val sessionExpires: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("session_expires")

    /** Database column is_registered SqlType(bool), Default(None) */
    val isRegistered: Rep[Option[Boolean]] =
      column[Option[Boolean]]("is_registered", O.Default(None))

    /** Database column valid SqlType(bool), Default(None) */
    val valid: Rep[Option[Boolean]] = column[Option[Boolean]]("valid", O.Default(None))

    /**
     * Foreign key referencing ContactEmail (database name
     * user_login_token_session_contact_email_id_fkey)
     */
    lazy val contactEmailFk = foreignKey(
      "user_login_token_session_contact_email_id_fkey",
      contactEmailId,
      ContactEmail,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /**
     * Foreign key referencing ContactPhone (database name
     * user_login_token_session_contact_phone_id_fkey)
     */
    lazy val contactPhoneFk = foreignKey(
      "user_login_token_session_contact_phone_id_fkey",
      contactPhoneId,
      ContactPhone,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)
  }

  /** Collection-like TableQuery object for table UserLoginTokenSession */
  lazy val UserLoginTokenSession = new TableQuery(tag => new UserLoginTokenSession(tag))

  /**
   * Entity class storing rows of table UserRole
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param username
   *   Database column username SqlType(varchar)
   * @param dictPermissionGroupId
   *   Database column dict_permission_group_id SqlType(uuid), Default(None)
   * @param personId
   *   Database column person_id SqlType(uuid)
   */
  case class UserRoleRow(
    id: java.util.UUID,
    username: String,
    dictPermissionGroupId: Option[java.util.UUID] = None,
    personId: java.util.UUID,
  )

  /** GetResult implicit for fetching UserRoleRow objects using plain SQL queries */
  implicit def GetResultUserRoleRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[java.util.UUID]],
  ): GR[UserRoleRow] = GR {
    prs =>
      import prs._
      (UserRoleRow.apply _).tupled((
        <<[java.util.UUID],
        <<[String],
        <<?[java.util.UUID],
        <<[java.util.UUID],
      ))
  }

  /**
   * Table description of table user_role. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class UserRole(_tableTag: Tag) extends profile.api.Table[UserRoleRow](_tableTag, "user_role") {
    def * = ((id, username, dictPermissionGroupId, personId)).mapTo[UserRoleRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? =
      ((Rep.Some(id), Rep.Some(username), dictPermissionGroupId, Rep.Some(personId))).shaped.<>(
        { r =>
          import r._; _1.map(_ => (UserRoleRow.apply _).tupled((_1.get, _2.get, _3, _4.get)))
        },
        (_: Any) => throw new Exception("Inserting into ? projection not supported."),
      )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column username SqlType(varchar) */
    val username: Rep[String] = column[String]("username")

    /** Database column dict_permission_group_id SqlType(uuid), Default(None) */
    val dictPermissionGroupId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_permission_group_id", O.Default(None))

    /** Database column person_id SqlType(uuid) */
    val personId: Rep[java.util.UUID] = column[java.util.UUID]("person_id")

    /** Uniqueness Index over (username) (database name user_role_username_key) */
    val index1 = index("user_role_username_key", username, unique = true)
  }

  /** Collection-like TableQuery object for table UserRole */
  lazy val UserRole = new TableQuery(tag => new UserRole(tag))

  /**
   * Entity class storing rows of table UserRoleResetToken
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid)
   * @param expires
   *   Database column expires SqlType(timestamp)
   * @param valid
   *   Database column valid SqlType(bool)
   */
  case class UserRoleResetTokenRow(
    id: java.util.UUID,
    userRoleId: java.util.UUID,
    expires: java.sql.Timestamp,
    valid: Boolean,
  )

  /** GetResult implicit for fetching UserRoleResetTokenRow objects using plain SQL queries */
  implicit def GetResultUserRoleResetTokenRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[java.sql.Timestamp],
    e2: GR[Boolean],
  ): GR[UserRoleResetTokenRow] = GR {
    prs =>
      import prs._
      (UserRoleResetTokenRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.sql.Timestamp],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table user_role_reset_token. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class UserRoleResetToken(_tableTag: Tag)
      extends profile.api.Table[UserRoleResetTokenRow](_tableTag, "user_role_reset_token") {
    def * = ((id, userRoleId, expires, valid)).mapTo[UserRoleResetTokenRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(userRoleId), Rep.Some(expires), Rep.Some(valid))).shaped.<>(
      { r =>
        import r._;
        _1.map(_ => (UserRoleResetTokenRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column user_role_id SqlType(uuid) */
    val userRoleId: Rep[java.util.UUID] = column[java.util.UUID]("user_role_id")

    /** Database column expires SqlType(timestamp) */
    val expires: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("expires")

    /** Database column valid SqlType(bool) */
    val valid: Rep[Boolean] = column[Boolean]("valid")

    /** Foreign key referencing Users (database name fk_reset_token_user_role_id) */
    lazy val usersFk = foreignKey("fk_reset_token_user_role_id", userRoleId, Users)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table UserRoleResetToken */
  lazy val UserRoleResetToken = new TableQuery(tag => new UserRoleResetToken(tag))

  /**
   * Entity class storing rows of table UserRoleSession
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param tenantId
   *   Database column tenant_id SqlType(uuid)
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid)
   * @param sessionToken
   *   Database column session_token SqlType(varchar)
   * @param refreshToken
   *   Database column refresh_token SqlType(varchar)
   * @param sessionExpires
   *   Database column session_expires SqlType(timestamp)
   * @param refreshExpires
   *   Database column refresh_expires SqlType(timestamp)
   * @param valid
   *   Database column valid SqlType(bool), Default(None)
   */
  case class UserRoleSessionRow(
    id: java.util.UUID,
    tenantId: java.util.UUID,
    userRoleId: java.util.UUID,
    sessionToken: String,
    refreshToken: String,
    sessionExpires: java.sql.Timestamp,
    refreshExpires: java.sql.Timestamp,
    valid: Option[Boolean] = None,
  )

  /** GetResult implicit for fetching UserRoleSessionRow objects using plain SQL queries */
  implicit def GetResultUserRoleSessionRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[java.sql.Timestamp],
    e3: GR[Option[Boolean]],
  ): GR[UserRoleSessionRow] = GR {
    prs =>
      import prs._
      (UserRoleSessionRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
        <<?[Boolean],
      ))
  }

  /**
   * Table description of table user_role_session. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class UserRoleSession(_tableTag: Tag)
      extends profile.api.Table[UserRoleSessionRow](_tableTag, "user_role_session") {

    def * = (
      (
        id,
        tenantId,
        userRoleId,
        sessionToken,
        refreshToken,
        sessionExpires,
        refreshExpires,
        valid,
      ),
    ).mapTo[UserRoleSessionRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(tenantId),
        Rep.Some(userRoleId),
        Rep.Some(sessionToken),
        Rep.Some(refreshToken),
        Rep.Some(sessionExpires),
        Rep.Some(refreshExpires),
        valid,
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (UserRoleSessionRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
            _8,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column tenant_id SqlType(uuid) */
    val tenantId: Rep[java.util.UUID] = column[java.util.UUID]("tenant_id")

    /** Database column user_role_id SqlType(uuid) */
    val userRoleId: Rep[java.util.UUID] = column[java.util.UUID]("user_role_id")

    /** Database column session_token SqlType(varchar) */
    val sessionToken: Rep[String] = column[String]("session_token")

    /** Database column refresh_token SqlType(varchar) */
    val refreshToken: Rep[String] = column[String]("refresh_token")

    /** Database column session_expires SqlType(timestamp) */
    val sessionExpires: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("session_expires")

    /** Database column refresh_expires SqlType(timestamp) */
    val refreshExpires: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("refresh_expires")

    /** Database column valid SqlType(bool), Default(None) */
    val valid: Rep[Option[Boolean]] = column[Option[Boolean]]("valid", O.Default(None))

    /** Foreign key referencing Users (database name user_role_session_user_role_id_fkey) */
    lazy val usersFk = foreignKey("user_role_session_user_role_id_fkey", userRoleId, Users)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table UserRoleSession */
  lazy val UserRoleSession = new TableQuery(tag => new UserRoleSession(tag))

  /**
   * Entity class storing rows of table Users
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param personId
   *   Database column person_id SqlType(uuid)
   * @param username
   *   Database column username SqlType(varchar)
   * @param active
   *   Database column active SqlType(bool), Default(Some(true))
   * @param hash
   *   Database column hash SqlType(varchar), Default(None)
   * @param secure
   *   Database column secure SqlType(varchar), Default(None)
   * @param locked
   *   Database column locked SqlType(bool), Default(false)
   */
  case class UsersRow(
    id: java.util.UUID,
    personId: java.util.UUID,
    username: String,
    active: Option[Boolean] = Some(true),
    hash: Option[String] = None,
    secure: Option[String] = None,
    locked: Boolean = false,
  )

  /** GetResult implicit for fetching UsersRow objects using plain SQL queries */
  implicit def GetResultUsersRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[Boolean]],
    e3: GR[Option[String]],
    e4: GR[Boolean],
  ): GR[UsersRow] = GR {
    prs =>
      import prs._
      (UsersRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
        <<?[Boolean],
        <<?[String],
        <<?[String],
        <<[Boolean],
      ))
  }

  /**
   * Table description of table users. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class Users(_tableTag: Tag) extends profile.api.Table[UsersRow](_tableTag, "users") {
    def * = ((id, personId, username, active, hash, secure, locked)).mapTo[UsersRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(personId),
        Rep.Some(username),
        active,
        hash,
        secure,
        Rep.Some(locked),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ => (UsersRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5, _6, _7.get)))
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column person_id SqlType(uuid) */
    val personId: Rep[java.util.UUID] = column[java.util.UUID]("person_id")

    /** Database column username SqlType(varchar) */
    val username: Rep[String] = column[String]("username")

    /** Database column active SqlType(bool), Default(Some(true)) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(Some(true)))

    /** Database column hash SqlType(varchar), Default(None) */
    val hash: Rep[Option[String]] = column[Option[String]]("hash", O.Default(None))

    /** Database column secure SqlType(varchar), Default(None) */
    val secure: Rep[Option[String]] = column[Option[String]]("secure", O.Default(None))

    /** Database column locked SqlType(bool), Default(false) */
    val locked: Rep[Boolean] = column[Boolean]("locked", O.Default(false))

    /** Foreign key referencing Person (database name users_person_id_fkey) */
    lazy val personFk = foreignKey("users_person_id_fkey", personId, Person)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Uniqueness Index over (username) (database name users_username_key) */
    val index1 = index("users_username_key", username, unique = true)
  }

  /** Collection-like TableQuery object for table Users */
  lazy val Users = new TableQuery(tag => new Users(tag))

  /**
   * Entity class storing rows of table UserTask
   * @param id
   *   Database column id SqlType(uuid), PrimaryKey
   * @param typeOfWork
   *   Database column type_of_work SqlType(uuid)
   * @param displayName
   *   Database column display_name SqlType(varchar)
   * @param description
   *   Database column description SqlType(varchar)
   * @param dictWorkDuration
   *   Database column dict_work_duration SqlType(uuid)
   * @param blockId
   *   Database column block_id SqlType(uuid)
   * @param active
   *   Database column active SqlType(bool), Default(Some(true))
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class UserTaskRow(
    id: java.util.UUID,
    typeOfWork: java.util.UUID,
    displayName: String,
    description: String,
    dictWorkDuration: java.util.UUID,
    blockId: java.util.UUID,
    active: Option[Boolean] = Some(true),
    createdAt: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching UserTaskRow objects using plain SQL queries */
  implicit def GetResultUserTaskRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[String],
    e2: GR[Option[Boolean]],
    e3: GR[java.sql.Timestamp],
  ): GR[UserTaskRow] = GR {
    prs =>
      import prs._
      (UserTaskRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[String],
        <<[String],
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[Boolean],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table user_task. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class UserTask(_tableTag: Tag) extends profile.api.Table[UserTaskRow](_tableTag, "user_task") {

    def * = (
      (
        id,
        typeOfWork,
        displayName,
        description,
        dictWorkDuration,
        blockId,
        active,
        createdAt,
      ),
    ).mapTo[UserTaskRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(typeOfWork),
        Rep.Some(displayName),
        Rep.Some(description),
        Rep.Some(dictWorkDuration),
        Rep.Some(blockId),
        active,
        Rep.Some(createdAt),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (UserTaskRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6.get,
            _7,
            _8.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)

    /** Database column type_of_work SqlType(uuid) */
    val typeOfWork: Rep[java.util.UUID] = column[java.util.UUID]("type_of_work")

    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")

    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")

    /** Database column dict_work_duration SqlType(uuid) */
    val dictWorkDuration: Rep[java.util.UUID] = column[java.util.UUID]("dict_work_duration")

    /** Database column block_id SqlType(uuid) */
    val blockId: Rep[java.util.UUID] = column[java.util.UUID]("block_id")

    /** Database column active SqlType(bool), Default(Some(true)) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(Some(true)))

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing Blocks (database name user_task_block_id_fkey) */
    lazy val blocksFk = foreignKey("user_task_block_id_fkey", blockId, Blocks)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /**
     * Foreign key referencing DictWorkDuration (database name user_task_dict_work_duration_fkey)
     */
    lazy val dictWorkDurationFk = foreignKey(
      "user_task_dict_work_duration_fkey",
      dictWorkDuration,
      DictWorkDuration,
    )(r => r.id, onUpdate = ForeignKeyAction.NoAction, onDelete = ForeignKeyAction.NoAction)

    /** Foreign key referencing DictWorkTypes (database name user_task_type_of_work_fkey) */
    lazy val dictWorkTypesFk = foreignKey("user_task_type_of_work_fkey", typeOfWork, DictWorkTypes)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table UserTask */
  lazy val UserTask = new TableQuery(tag => new UserTask(tag))

  /**
   * Entity class storing rows of table VBilling
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param description
   *   Database column description SqlType(varchar), Default(None)
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param totalBill
   *   Database column total_bill SqlType(numeric), Default(None)
   * @param year
   *   Database column year SqlType(int4), Default(None)
   * @param month
   *   Database column month SqlType(int4), Default(None)
   * @param dateTime
   *   Database column date_time SqlType(timestamp), Default(None)
   * @param rn
   *   Database column rn SqlType(int8), Default(None)
   */
  case class VBillingRow(
    id: Option[java.util.UUID] = None,
    description: Option[String] = None,
    houseId: Option[java.util.UUID] = None,
    totalBill: Option[scala.math.BigDecimal] = None,
    year: Option[Int] = None,
    month: Option[Int] = None,
    dateTime: Option[java.sql.Timestamp] = None,
    rn: Option[Long] = None,
  )

  /** GetResult implicit for fetching VBillingRow objects using plain SQL queries */
  implicit def GetResultVBillingRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[scala.math.BigDecimal]],
    e3: GR[Option[Int]],
    e4: GR[Option[java.sql.Timestamp]],
    e5: GR[Option[Long]],
  ): GR[VBillingRow] = GR {
    prs =>
      import prs._
      (VBillingRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[scala.math.BigDecimal],
        <<?[Int],
        <<?[Int],
        <<?[java.sql.Timestamp],
        <<?[Long],
      ))
  }

  /**
   * Table description of table v_billing. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class VBilling(_tableTag: Tag)
      extends profile.api.Table[VBillingRow](_tableTag, "v_billing")
      with QueryExtender.HasSortColumns {
    def * = ((id, description, houseId, totalBill, year, month, dateTime, rn)).mapTo[VBillingRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column description SqlType(varchar), Default(None) */
    val description: Rep[Option[String]] = column[Option[String]]("description", O.Default(None))

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column total_bill SqlType(numeric), Default(None) */
    val totalBill: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("total_bill", O.Default(None))

    /** Database column year SqlType(int4), Default(None) */
    val year: Rep[Option[Int]] = column[Option[Int]]("year", O.Default(None))

    /** Database column month SqlType(int4), Default(None) */
    val month: Rep[Option[Int]] = column[Option[Int]]("month", O.Default(None))

    /** Database column date_time SqlType(timestamp), Default(None) */
    val dateTime: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("date_time", O.Default(None))

    /** Database column rn SqlType(int8), Default(None) */
    val rn: Rep[Option[Long]] = column[Option[Long]]("rn", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"          -> this.id,
      "description" -> this.description,
      "houseId"     -> this.houseId,
      "totalBill"   -> this.totalBill,
      "year"        -> this.year,
      "month"       -> this.month,
      "dateTime"    -> this.dateTime,
      "rn"          -> this.rn,
    )
  }

  /** Collection-like TableQuery object for table VBilling */
  lazy val VBilling = new TableQuery(tag => new VBilling(tag))

  /**
   * Entity class storing rows of table VBlockHasSubscriptions
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param displayName
   *   Database column display_name SqlType(varchar), Default(None)
   * @param description
   *   Database column description SqlType(varchar), Default(None)
   * @param subscriptionCategory
   *   Database column subscription_category SqlType(uuid), Default(None)
   * @param subscriptionType
   *   Database column subscription_type SqlType(uuid), Default(None)
   * @param amount
   *   Database column amount SqlType(numeric), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(None)
   * @param validStart
   *   Database column valid_start SqlType(date), Default(None)
   * @param validEnd
   *   Database column valid_end SqlType(date), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp), Default(None)
   * @param dictSubscriptionCategoryTypeCode
   *   Database column dict_subscription_category_type_code SqlType(varchar), Default(None)
   * @param dictSubscriptionCategoryTypeDescription
   *   Database column dict_subscription_category_type_description SqlType(varchar), Default(None)
   * @param dictSubscriptionCategoryTypeDisplayName
   *   Database column dict_subscription_category_type_display_name SqlType(varchar), Default(None)
   * @param dictSubscriptionTypeCode
   *   Database column dict_subscription_type_code SqlType(varchar), Default(None)
   * @param dictSubscriptionTypeDescription
   *   Database column dict_subscription_type_description SqlType(varchar), Default(None)
   * @param dictSubscriptionTypeDisplayName
   *   Database column dict_subscription_type_display_name SqlType(varchar), Default(None)
   * @param startMonth
   *   Database column start_month SqlType(float8), Default(None)
   * @param startYear
   *   Database column start_year SqlType(float8), Default(None)
   * @param endMonth
   *   Database column end_month SqlType(float8), Default(None)
   * @param endYear
   *   Database column end_year SqlType(float8), Default(None)
   * @param blockId
   *   Database column block_id SqlType(uuid), Default(None)
   */
  case class VBlockHasSubscriptionsRow(
    id: Option[java.util.UUID] = None,
    displayName: Option[String] = None,
    description: Option[String] = None,
    subscriptionCategory: Option[java.util.UUID] = None,
    subscriptionType: Option[java.util.UUID] = None,
    amount: Option[scala.math.BigDecimal] = None,
    active: Option[Boolean] = None,
    validStart: Option[java.sql.Date] = None,
    validEnd: Option[java.sql.Date] = None,
    createdDate: Option[java.sql.Timestamp] = None,
    dictSubscriptionCategoryTypeCode: Option[String] = None,
    dictSubscriptionCategoryTypeDescription: Option[String] = None,
    dictSubscriptionCategoryTypeDisplayName: Option[String] = None,
    dictSubscriptionTypeCode: Option[String] = None,
    dictSubscriptionTypeDescription: Option[String] = None,
    dictSubscriptionTypeDisplayName: Option[String] = None,
    startMonth: Option[Double] = None,
    startYear: Option[Double] = None,
    endMonth: Option[Double] = None,
    endYear: Option[Double] = None,
    blockId: Option[java.util.UUID] = None,
  )

  /** GetResult implicit for fetching VBlockHasSubscriptionsRow objects using plain SQL queries */
  implicit def GetResultVBlockHasSubscriptionsRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[scala.math.BigDecimal]],
    e3: GR[Option[Boolean]],
    e4: GR[Option[java.sql.Date]],
    e5: GR[Option[java.sql.Timestamp]],
    e6: GR[Option[Double]],
  ): GR[VBlockHasSubscriptionsRow] = GR {
    prs =>
      import prs._
      (VBlockHasSubscriptionsRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[scala.math.BigDecimal],
        <<?[Boolean],
        <<?[java.sql.Date],
        <<?[java.sql.Date],
        <<?[java.sql.Timestamp],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[Double],
        <<?[Double],
        <<?[Double],
        <<?[Double],
        <<?[java.util.UUID],
      ))
  }

  /**
   * Table description of table v_block_has_subscriptions. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class VBlockHasSubscriptions(_tableTag: Tag)
      extends profile.api.Table[VBlockHasSubscriptionsRow](_tableTag, "v_block_has_subscriptions")
      with QueryExtender.HasSortColumns {

    def * = (
      (
        id,
        displayName,
        description,
        subscriptionCategory,
        subscriptionType,
        amount,
        active,
        validStart,
        validEnd,
        createdDate,
        dictSubscriptionCategoryTypeCode,
        dictSubscriptionCategoryTypeDescription,
        dictSubscriptionCategoryTypeDisplayName,
        dictSubscriptionTypeCode,
        dictSubscriptionTypeDescription,
        dictSubscriptionTypeDisplayName,
        startMonth,
        startYear,
        endMonth,
        endYear,
        blockId,
      ),
    ).mapTo[VBlockHasSubscriptionsRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column display_name SqlType(varchar), Default(None) */
    val displayName: Rep[Option[String]] = column[Option[String]]("display_name", O.Default(None))

    /** Database column description SqlType(varchar), Default(None) */
    val description: Rep[Option[String]] = column[Option[String]]("description", O.Default(None))

    /** Database column subscription_category SqlType(uuid), Default(None) */
    val subscriptionCategory: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("subscription_category", O.Default(None))

    /** Database column subscription_type SqlType(uuid), Default(None) */
    val subscriptionType: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("subscription_type", O.Default(None))

    /** Database column amount SqlType(numeric), Default(None) */
    val amount: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("amount", O.Default(None))

    /** Database column active SqlType(bool), Default(None) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(None))

    /** Database column valid_start SqlType(date), Default(None) */
    val validStart: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("valid_start", O.Default(None))

    /** Database column valid_end SqlType(date), Default(None) */
    val validEnd: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("valid_end", O.Default(None))

    /** Database column created_date SqlType(timestamp), Default(None) */
    val createdDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_date", O.Default(None))

    /** Database column dict_subscription_category_type_code SqlType(varchar), Default(None) */
    val dictSubscriptionCategoryTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_category_type_code", O.Default(None))

    /**
     * Database column dict_subscription_category_type_description SqlType(varchar), Default(None)
     */
    val dictSubscriptionCategoryTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_category_type_description", O.Default(None))

    /**
     * Database column dict_subscription_category_type_display_name SqlType(varchar), Default(None)
     */
    val dictSubscriptionCategoryTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_category_type_display_name", O.Default(None))

    /** Database column dict_subscription_type_code SqlType(varchar), Default(None) */
    val dictSubscriptionTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_type_code", O.Default(None))

    /** Database column dict_subscription_type_description SqlType(varchar), Default(None) */
    val dictSubscriptionTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_type_description", O.Default(None))

    /** Database column dict_subscription_type_display_name SqlType(varchar), Default(None) */
    val dictSubscriptionTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_type_display_name", O.Default(None))

    /** Database column start_month SqlType(float8), Default(None) */
    val startMonth: Rep[Option[Double]] = column[Option[Double]]("start_month", O.Default(None))

    /** Database column start_year SqlType(float8), Default(None) */
    val startYear: Rep[Option[Double]] = column[Option[Double]]("start_year", O.Default(None))

    /** Database column end_month SqlType(float8), Default(None) */
    val endMonth: Rep[Option[Double]] = column[Option[Double]]("end_month", O.Default(None))

    /** Database column end_year SqlType(float8), Default(None) */
    val endYear: Rep[Option[Double]] = column[Option[Double]]("end_year", O.Default(None))

    /** Database column block_id SqlType(uuid), Default(None) */
    val blockId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("block_id", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"                                      -> this.id,
      "displayName"                             -> this.displayName,
      "description"                             -> this.description,
      "subscriptionCategory"                    -> this.subscriptionCategory,
      "subscriptionType"                        -> this.subscriptionType,
      "amount"                                  -> this.amount,
      "active"                                  -> this.active,
      "validStart"                              -> this.validStart,
      "validEnd"                                -> this.validEnd,
      "createdDate"                             -> this.createdDate,
      "dictSubscriptionCategoryTypeCode"        -> this.dictSubscriptionCategoryTypeCode,
      "dictSubscriptionCategoryTypeDescription" -> this.dictSubscriptionCategoryTypeDescription,
      "dictSubscriptionCategoryTypeDisplayName" -> this.dictSubscriptionCategoryTypeDisplayName,
      "dictSubscriptionTypeCode"                -> this.dictSubscriptionTypeCode,
      "dictSubscriptionTypeDescription"         -> this.dictSubscriptionTypeDescription,
      "dictSubscriptionTypeDisplayName"         -> this.dictSubscriptionTypeDisplayName,
      "startMonth"                              -> this.startMonth,
      "startYear"                               -> this.startYear,
      "endMonth"                                -> this.endMonth,
      "endYear"                                 -> this.endYear,
      "blockId"                                 -> this.blockId,
    )
  }

  /** Collection-like TableQuery object for table VBlockHasSubscriptions */
  lazy val VBlockHasSubscriptions = new TableQuery(tag => new VBlockHasSubscriptions(tag))

  /**
   * Entity class storing rows of table VExpenses
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param description
   *   Database column description SqlType(varchar), Default(None)
   * @param expensesCategory
   *   Database column expenses_category SqlType(uuid), Default(None)
   * @param expensesType
   *   Database column expenses_type SqlType(uuid), Default(None)
   * @param appliesTo
   *   Database column applies_to SqlType(uuid), Default(None)
   * @param blockId
   *   Database column block_id SqlType(uuid), Default(None)
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param amount
   *   Database column amount SqlType(numeric), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(None)
   * @param spendDate
   *   Database column spend_date SqlType(date), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp), Default(None)
   * @param dictExpensesCategoryTypeCode
   *   Database column dict_expenses_category_type_code SqlType(varchar), Default(None)
   * @param dictExpensesCategoryTypeDescription
   *   Database column dict_expenses_category_type_description SqlType(varchar), Default(None)
   * @param dictExpensesCategoryTypeDisplayName
   *   Database column dict_expenses_category_type_display_name SqlType(varchar), Default(None)
   * @param dictExpensesTypeCode
   *   Database column dict_expenses_type_code SqlType(varchar), Default(None)
   * @param dictExpensesTypeDescription
   *   Database column dict_expenses_type_description SqlType(varchar), Default(None)
   * @param dictExpensesTypeDisplayName
   *   Database column dict_expenses_type_display_name SqlType(varchar), Default(None)
   * @param appliesToCode
   *   Database column applies_to_code SqlType(varchar), Default(None)
   * @param appliesToDescription
   *   Database column applies_to_description SqlType(varchar), Default(None)
   * @param appliesToDisplayName
   *   Database column applies_to_display_name SqlType(varchar), Default(None)
   * @param houseNumber
   *   Database column house_number SqlType(int4), Default(None)
   * @param blockName
   *   Database column block_name SqlType(varchar), Default(None)
   * @param month
   *   Database column month SqlType(float8), Default(None)
   * @param year
   *   Database column year SqlType(float8), Default(None)
   */
  case class VExpensesRow(
    id: Option[java.util.UUID] = None,
    description: Option[String] = None,
    expensesCategory: Option[java.util.UUID] = None,
    expensesType: Option[java.util.UUID] = None,
    appliesTo: Option[java.util.UUID] = None,
    blockId: Option[java.util.UUID] = None,
    houseId: Option[java.util.UUID] = None,
    amount: Option[scala.math.BigDecimal] = None,
    active: Option[Boolean] = None,
    spendDate: Option[java.sql.Date] = None,
    createdDate: Option[java.sql.Timestamp] = None,
    dictExpensesCategoryTypeCode: Option[String] = None,
    dictExpensesCategoryTypeDescription: Option[String] = None,
    dictExpensesCategoryTypeDisplayName: Option[String] = None,
    dictExpensesTypeCode: Option[String] = None,
    dictExpensesTypeDescription: Option[String] = None,
    dictExpensesTypeDisplayName: Option[String] = None,
    appliesToCode: Option[String] = None,
    appliesToDescription: Option[String] = None,
    appliesToDisplayName: Option[String] = None,
    houseNumber: Option[Int] = None,
    blockName: Option[String] = None,
    month: Option[Double] = None,
    year: Option[Double] = None,
  )

  /** GetResult implicit for fetching VExpensesRow objects using plain SQL queries */
  implicit def GetResultVExpensesRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[scala.math.BigDecimal]],
    e3: GR[Option[Boolean]],
    e4: GR[Option[java.sql.Date]],
    e5: GR[Option[java.sql.Timestamp]],
    e6: GR[Option[Int]],
    e7: GR[Option[Double]],
  ): GR[VExpensesRow] = GR {
    prs =>
      import prs._
      VExpensesRow(
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[scala.math.BigDecimal],
        <<?[Boolean],
        <<?[java.sql.Date],
        <<?[java.sql.Timestamp],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[Int],
        <<?[String],
        <<?[Double],
        <<?[Double],
      )
  }

  /**
   * Table description of table v_expenses. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class VExpenses(_tableTag: Tag)
      extends profile.api.Table[VExpensesRow](_tableTag, "v_expenses")
      with QueryExtender.HasSortColumns {

    def * =
      (id :: description :: expensesCategory :: expensesType :: appliesTo :: blockId :: houseId :: amount :: active :: spendDate :: createdDate :: dictExpensesCategoryTypeCode :: dictExpensesCategoryTypeDescription :: dictExpensesCategoryTypeDisplayName :: dictExpensesTypeCode :: dictExpensesTypeDescription :: dictExpensesTypeDisplayName :: appliesToCode :: appliesToDescription :: appliesToDisplayName :: houseNumber :: blockName :: month :: year :: HNil).mapTo[
        VExpensesRow,
      ]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column description SqlType(varchar), Default(None) */
    val description: Rep[Option[String]] = column[Option[String]]("description", O.Default(None))

    /** Database column expenses_category SqlType(uuid), Default(None) */
    val expensesCategory: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("expenses_category", O.Default(None))

    /** Database column expenses_type SqlType(uuid), Default(None) */
    val expensesType: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("expenses_type", O.Default(None))

    /** Database column applies_to SqlType(uuid), Default(None) */
    val appliesTo: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("applies_to", O.Default(None))

    /** Database column block_id SqlType(uuid), Default(None) */
    val blockId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("block_id", O.Default(None))

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column amount SqlType(numeric), Default(None) */
    val amount: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("amount", O.Default(None))

    /** Database column active SqlType(bool), Default(None) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(None))

    /** Database column spend_date SqlType(date), Default(None) */
    val spendDate: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("spend_date", O.Default(None))

    /** Database column created_date SqlType(timestamp), Default(None) */
    val createdDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_date", O.Default(None))

    /** Database column dict_expenses_category_type_code SqlType(varchar), Default(None) */
    val dictExpensesCategoryTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_expenses_category_type_code", O.Default(None))

    /** Database column dict_expenses_category_type_description SqlType(varchar), Default(None) */
    val dictExpensesCategoryTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_expenses_category_type_description", O.Default(None))

    /** Database column dict_expenses_category_type_display_name SqlType(varchar), Default(None) */
    val dictExpensesCategoryTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_expenses_category_type_display_name", O.Default(None))

    /** Database column dict_expenses_type_code SqlType(varchar), Default(None) */
    val dictExpensesTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_expenses_type_code", O.Default(None))

    /** Database column dict_expenses_type_description SqlType(varchar), Default(None) */
    val dictExpensesTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_expenses_type_description", O.Default(None))

    /** Database column dict_expenses_type_display_name SqlType(varchar), Default(None) */
    val dictExpensesTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_expenses_type_display_name", O.Default(None))

    /** Database column applies_to_code SqlType(varchar), Default(None) */
    val appliesToCode: Rep[Option[String]] =
      column[Option[String]]("applies_to_code", O.Default(None))

    /** Database column applies_to_description SqlType(varchar), Default(None) */
    val appliesToDescription: Rep[Option[String]] =
      column[Option[String]]("applies_to_description", O.Default(None))

    /** Database column applies_to_display_name SqlType(varchar), Default(None) */
    val appliesToDisplayName: Rep[Option[String]] =
      column[Option[String]]("applies_to_display_name", O.Default(None))

    /** Database column house_number SqlType(int4), Default(None) */
    val houseNumber: Rep[Option[Int]] = column[Option[Int]]("house_number", O.Default(None))

    /** Database column block_name SqlType(varchar), Default(None) */
    val blockName: Rep[Option[String]] = column[Option[String]]("block_name", O.Default(None))

    /** Database column month SqlType(float8), Default(None) */
    val month: Rep[Option[Double]] = column[Option[Double]]("month", O.Default(None))

    /** Database column year SqlType(float8), Default(None) */
    val year: Rep[Option[Double]] = column[Option[Double]]("year", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"                                  -> this.id,
      "description"                         -> this.description,
      "expensesCategory"                    -> this.expensesCategory,
      "expensesType"                        -> this.expensesType,
      "appliesTo"                           -> this.appliesTo,
      "blockId"                             -> this.blockId,
      "houseId"                             -> this.houseId,
      "amount"                              -> this.amount,
      "active"                              -> this.active,
      "spendDate"                           -> this.spendDate,
      "createdDate"                         -> this.createdDate,
      "dictExpensesCategoryTypeCode"        -> this.dictExpensesCategoryTypeCode,
      "dictExpensesCategoryTypeDescription" -> this.dictExpensesCategoryTypeDescription,
      "dictExpensesCategoryTypeDisplayName" -> this.dictExpensesCategoryTypeDisplayName,
      "dictExpensesTypeCode"                -> this.dictExpensesTypeCode,
      "dictExpensesTypeDescription"         -> this.dictExpensesTypeDescription,
      "dictExpensesTypeDisplayName"         -> this.dictExpensesTypeDisplayName,
      "appliesToCode"                       -> this.appliesToCode,
      "appliesToDescription"                -> this.appliesToDescription,
      "appliesToDisplayName"                -> this.appliesToDisplayName,
      "houseNumber"                         -> this.houseNumber,
      "blockName"                           -> this.blockName,
      "month"                               -> this.month,
      "year"                                -> this.year,
    )
  }

  /** Collection-like TableQuery object for table VExpenses */
  lazy val VExpenses = new TableQuery(tag => new VExpenses(tag))

  /**
   * Entity class storing rows of table VHouse
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param name
   *   Database column name SqlType(varchar), Default(None)
   * @param number
   *   Database column number SqlType(int4), Default(None)
   * @param houseGroup
   *   Database column house_group SqlType(uuid), Default(None)
   * @param floor
   *   Database column floor SqlType(uuid), Default(None)
   * @param area
   *   Database column area SqlType(varchar), Default(None)
   * @param areaUnits
   *   Database column area_units SqlType(uuid), Default(None)
   * @param blockId
   *   Database column block_id SqlType(uuid), Default(None)
   * @param occupiedBy
   *   Database column occupied_by SqlType(uuid), Default(None)
   * @param ownerId
   *   Database column owner_id SqlType(uuid), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp), Default(None)
   * @param dictHouseStatusId
   *   Database column dict_house_status_id SqlType(uuid), Default(None)
   * @param floorNumber
   *   Database column floor_number SqlType(int4), Default(None)
   * @param dictAreaUnitsDisplayName
   *   Database column dict_area_units_display_name SqlType(varchar), Default(None)
   * @param blockName
   *   Database column block_name SqlType(varchar), Default(None)
   * @param occupiedByUser
   *   Database column occupied_by_user SqlType(varchar), Default(None)
   * @param ownerUser
   *   Database column owner_user SqlType(varchar), Default(None)
   * @param dictHouseStatusDisplayName
   *   Database column dict_house_status_display_name SqlType(varchar), Default(None)
   * @param dictHouseStatusDescription
   *   Database column dict_house_status_description SqlType(varchar), Default(None)
   * @param dictHouseStatusCode
   *   Database column dict_house_status_code SqlType(varchar), Default(None)
   */
  case class VHouseRow(
    id: Option[java.util.UUID] = None,
    name: Option[String] = None,
    number: Option[Int] = None,
    houseGroup: Option[java.util.UUID] = None,
    floor: Option[java.util.UUID] = None,
    area: Option[String] = None,
    areaUnits: Option[java.util.UUID] = None,
    blockId: Option[java.util.UUID] = None,
    occupiedBy: Option[java.util.UUID] = None,
    ownerId: Option[java.util.UUID] = None,
    active: Option[Boolean] = None,
    createdDate: Option[java.sql.Timestamp] = None,
    dictHouseStatusId: Option[java.util.UUID] = None,
    floorNumber: Option[Int] = None,
    dictAreaUnitsDisplayName: Option[String] = None,
    blockName: Option[String] = None,
    occupiedByUser: Option[String] = None,
    ownerUser: Option[String] = None,
    dictHouseStatusDisplayName: Option[String] = None,
    dictHouseStatusDescription: Option[String] = None,
    dictHouseStatusCode: Option[String] = None,
  )

  /** GetResult implicit for fetching VHouseRow objects using plain SQL queries */
  implicit def GetResultVHouseRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[Int]],
    e3: GR[Option[Boolean]],
    e4: GR[Option[java.sql.Timestamp]],
  ): GR[VHouseRow] = GR {
    prs =>
      import prs._
      (VHouseRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[String],
        <<?[Int],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[Boolean],
        <<?[java.sql.Timestamp],
        <<?[java.util.UUID],
        <<?[Int],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
      ))
  }

  /**
   * Table description of table v_house. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class VHouse(_tableTag: Tag)
      extends profile.api.Table[VHouseRow](_tableTag, "v_house")
      with QueryExtender.HasSortColumns {

    def * = (
      (
        id,
        name,
        number,
        houseGroup,
        floor,
        area,
        areaUnits,
        blockId,
        occupiedBy,
        ownerId,
        active,
        createdDate,
        dictHouseStatusId,
        floorNumber,
        dictAreaUnitsDisplayName,
        blockName,
        occupiedByUser,
        ownerUser,
        dictHouseStatusDisplayName,
        dictHouseStatusDescription,
        dictHouseStatusCode,
      ),
    ).mapTo[VHouseRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column name SqlType(varchar), Default(None) */
    val name: Rep[Option[String]] = column[Option[String]]("name", O.Default(None))

    /** Database column number SqlType(int4), Default(None) */
    val number: Rep[Option[Int]] = column[Option[Int]]("number", O.Default(None))

    /** Database column house_group SqlType(uuid), Default(None) */
    val houseGroup: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_group", O.Default(None))

    /** Database column floor SqlType(uuid), Default(None) */
    val floor: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("floor", O.Default(None))

    /** Database column area SqlType(varchar), Default(None) */
    val area: Rep[Option[String]] = column[Option[String]]("area", O.Default(None))

    /** Database column area_units SqlType(uuid), Default(None) */
    val areaUnits: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("area_units", O.Default(None))

    /** Database column block_id SqlType(uuid), Default(None) */
    val blockId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("block_id", O.Default(None))

    /** Database column occupied_by SqlType(uuid), Default(None) */
    val occupiedBy: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("occupied_by", O.Default(None))

    /** Database column owner_id SqlType(uuid), Default(None) */
    val ownerId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("owner_id", O.Default(None))

    /** Database column active SqlType(bool), Default(None) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(None))

    /** Database column created_date SqlType(timestamp), Default(None) */
    val createdDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_date", O.Default(None))

    /** Database column dict_house_status_id SqlType(uuid), Default(None) */
    val dictHouseStatusId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_house_status_id", O.Default(None))

    /** Database column floor_number SqlType(int4), Default(None) */
    val floorNumber: Rep[Option[Int]] = column[Option[Int]]("floor_number", O.Default(None))

    /** Database column dict_area_units_display_name SqlType(varchar), Default(None) */
    val dictAreaUnitsDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_area_units_display_name", O.Default(None))

    /** Database column block_name SqlType(varchar), Default(None) */
    val blockName: Rep[Option[String]] = column[Option[String]]("block_name", O.Default(None))

    /** Database column occupied_by_user SqlType(varchar), Default(None) */
    val occupiedByUser: Rep[Option[String]] =
      column[Option[String]]("occupied_by_user", O.Default(None))

    /** Database column owner_user SqlType(varchar), Default(None) */
    val ownerUser: Rep[Option[String]] = column[Option[String]]("owner_user", O.Default(None))

    /** Database column dict_house_status_display_name SqlType(varchar), Default(None) */
    val dictHouseStatusDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_house_status_display_name", O.Default(None))

    /** Database column dict_house_status_description SqlType(varchar), Default(None) */
    val dictHouseStatusDescription: Rep[Option[String]] =
      column[Option[String]]("dict_house_status_description", O.Default(None))

    /** Database column dict_house_status_code SqlType(varchar), Default(None) */
    val dictHouseStatusCode: Rep[Option[String]] =
      column[Option[String]]("dict_house_status_code", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"                         -> this.id,
      "name"                       -> this.name,
      "number"                     -> this.number,
      "houseGroup"                 -> this.houseGroup,
      "floor"                      -> this.floor,
      "area"                       -> this.area,
      "areaUnits"                  -> this.areaUnits,
      "blockId"                    -> this.blockId,
      "occupiedBy"                 -> this.occupiedBy,
      "ownerId"                    -> this.ownerId,
      "active"                     -> this.active,
      "createdDate"                -> this.createdDate,
      "dictHouseStatusId"          -> this.dictHouseStatusId,
      "floorNumber"                -> this.floorNumber,
      "dictAreaUnitsDisplayName"   -> this.dictAreaUnitsDisplayName,
      "blockName"                  -> this.blockName,
      "occupiedByUser"             -> this.occupiedByUser,
      "ownerUser"                  -> this.ownerUser,
      "dictHouseStatusDisplayName" -> this.dictHouseStatusDisplayName,
      "dictHouseStatusDescription" -> this.dictHouseStatusDescription,
      "dictHouseStatusCode"        -> this.dictHouseStatusCode,
    )
  }

  /** Collection-like TableQuery object for table VHouse */
  lazy val VHouse = new TableQuery(tag => new VHouse(tag))

  /**
   * Entity class storing rows of table VHouseHasSubscriptions
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param displayName
   *   Database column display_name SqlType(varchar), Default(None)
   * @param description
   *   Database column description SqlType(varchar), Default(None)
   * @param subscriptionCategory
   *   Database column subscription_category SqlType(uuid), Default(None)
   * @param subscriptionType
   *   Database column subscription_type SqlType(uuid), Default(None)
   * @param amount
   *   Database column amount SqlType(numeric), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(None)
   * @param validStart
   *   Database column valid_start SqlType(date), Default(None)
   * @param validEnd
   *   Database column valid_end SqlType(date), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp), Default(None)
   * @param dictSubscriptionCategoryTypeCode
   *   Database column dict_subscription_category_type_code SqlType(varchar), Default(None)
   * @param dictSubscriptionCategoryTypeDescription
   *   Database column dict_subscription_category_type_description SqlType(varchar), Default(None)
   * @param dictSubscriptionCategoryTypeDisplayName
   *   Database column dict_subscription_category_type_display_name SqlType(varchar), Default(None)
   * @param dictSubscriptionTypeCode
   *   Database column dict_subscription_type_code SqlType(varchar), Default(None)
   * @param dictSubscriptionTypeDescription
   *   Database column dict_subscription_type_description SqlType(varchar), Default(None)
   * @param dictSubscriptionTypeDisplayName
   *   Database column dict_subscription_type_display_name SqlType(varchar), Default(None)
   * @param startMonth
   *   Database column start_month SqlType(float8), Default(None)
   * @param startYear
   *   Database column start_year SqlType(float8), Default(None)
   * @param endMonth
   *   Database column end_month SqlType(float8), Default(None)
   * @param endYear
   *   Database column end_year SqlType(float8), Default(None)
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param houseNumber
   *   Database column house_number SqlType(int4), Default(None)
   */
  case class VHouseHasSubscriptionsRow(
    id: Option[java.util.UUID] = None,
    displayName: Option[String] = None,
    description: Option[String] = None,
    subscriptionCategory: Option[java.util.UUID] = None,
    subscriptionType: Option[java.util.UUID] = None,
    amount: Option[scala.math.BigDecimal] = None,
    active: Option[Boolean] = None,
    validStart: Option[java.sql.Date] = None,
    validEnd: Option[java.sql.Date] = None,
    createdDate: Option[java.sql.Timestamp] = None,
    dictSubscriptionCategoryTypeCode: Option[String] = None,
    dictSubscriptionCategoryTypeDescription: Option[String] = None,
    dictSubscriptionCategoryTypeDisplayName: Option[String] = None,
    dictSubscriptionTypeCode: Option[String] = None,
    dictSubscriptionTypeDescription: Option[String] = None,
    dictSubscriptionTypeDisplayName: Option[String] = None,
    startMonth: Option[Double] = None,
    startYear: Option[Double] = None,
    endMonth: Option[Double] = None,
    endYear: Option[Double] = None,
    houseId: Option[java.util.UUID] = None,
    houseNumber: Option[Int] = None,
  )

  /** GetResult implicit for fetching VHouseHasSubscriptionsRow objects using plain SQL queries */
  implicit def GetResultVHouseHasSubscriptionsRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[scala.math.BigDecimal]],
    e3: GR[Option[Boolean]],
    e4: GR[Option[java.sql.Date]],
    e5: GR[Option[java.sql.Timestamp]],
    e6: GR[Option[Double]],
    e7: GR[Option[Int]],
  ): GR[VHouseHasSubscriptionsRow] = GR {
    prs =>
      import prs._
      (VHouseHasSubscriptionsRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[scala.math.BigDecimal],
        <<?[Boolean],
        <<?[java.sql.Date],
        <<?[java.sql.Date],
        <<?[java.sql.Timestamp],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[Double],
        <<?[Double],
        <<?[Double],
        <<?[Double],
        <<?[java.util.UUID],
        <<?[Int],
      ))
  }

  /**
   * Table description of table v_house_has_subscriptions. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class VHouseHasSubscriptions(_tableTag: Tag)
      extends profile.api.Table[VHouseHasSubscriptionsRow](_tableTag, "v_house_has_subscriptions")
      with QueryExtender.HasSortColumns {

    def * = (
      (
        id,
        displayName,
        description,
        subscriptionCategory,
        subscriptionType,
        amount,
        active,
        validStart,
        validEnd,
        createdDate,
        dictSubscriptionCategoryTypeCode,
        dictSubscriptionCategoryTypeDescription,
        dictSubscriptionCategoryTypeDisplayName,
        dictSubscriptionTypeCode,
        dictSubscriptionTypeDescription,
        dictSubscriptionTypeDisplayName,
        startMonth,
        startYear,
        endMonth,
        endYear,
        houseId,
        houseNumber,
      ),
    ).mapTo[VHouseHasSubscriptionsRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column display_name SqlType(varchar), Default(None) */
    val displayName: Rep[Option[String]] = column[Option[String]]("display_name", O.Default(None))

    /** Database column description SqlType(varchar), Default(None) */
    val description: Rep[Option[String]] = column[Option[String]]("description", O.Default(None))

    /** Database column subscription_category SqlType(uuid), Default(None) */
    val subscriptionCategory: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("subscription_category", O.Default(None))

    /** Database column subscription_type SqlType(uuid), Default(None) */
    val subscriptionType: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("subscription_type", O.Default(None))

    /** Database column amount SqlType(numeric), Default(None) */
    val amount: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("amount", O.Default(None))

    /** Database column active SqlType(bool), Default(None) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(None))

    /** Database column valid_start SqlType(date), Default(None) */
    val validStart: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("valid_start", O.Default(None))

    /** Database column valid_end SqlType(date), Default(None) */
    val validEnd: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("valid_end", O.Default(None))

    /** Database column created_date SqlType(timestamp), Default(None) */
    val createdDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_date", O.Default(None))

    /** Database column dict_subscription_category_type_code SqlType(varchar), Default(None) */
    val dictSubscriptionCategoryTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_category_type_code", O.Default(None))

    /**
     * Database column dict_subscription_category_type_description SqlType(varchar), Default(None)
     */
    val dictSubscriptionCategoryTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_category_type_description", O.Default(None))

    /**
     * Database column dict_subscription_category_type_display_name SqlType(varchar), Default(None)
     */
    val dictSubscriptionCategoryTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_category_type_display_name", O.Default(None))

    /** Database column dict_subscription_type_code SqlType(varchar), Default(None) */
    val dictSubscriptionTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_type_code", O.Default(None))

    /** Database column dict_subscription_type_description SqlType(varchar), Default(None) */
    val dictSubscriptionTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_type_description", O.Default(None))

    /** Database column dict_subscription_type_display_name SqlType(varchar), Default(None) */
    val dictSubscriptionTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_type_display_name", O.Default(None))

    /** Database column start_month SqlType(float8), Default(None) */
    val startMonth: Rep[Option[Double]] = column[Option[Double]]("start_month", O.Default(None))

    /** Database column start_year SqlType(float8), Default(None) */
    val startYear: Rep[Option[Double]] = column[Option[Double]]("start_year", O.Default(None))

    /** Database column end_month SqlType(float8), Default(None) */
    val endMonth: Rep[Option[Double]] = column[Option[Double]]("end_month", O.Default(None))

    /** Database column end_year SqlType(float8), Default(None) */
    val endYear: Rep[Option[Double]] = column[Option[Double]]("end_year", O.Default(None))

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column house_number SqlType(int4), Default(None) */
    val houseNumber: Rep[Option[Int]] = column[Option[Int]]("house_number", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"                                      -> this.id,
      "displayName"                             -> this.displayName,
      "description"                             -> this.description,
      "subscriptionCategory"                    -> this.subscriptionCategory,
      "subscriptionType"                        -> this.subscriptionType,
      "amount"                                  -> this.amount,
      "active"                                  -> this.active,
      "validStart"                              -> this.validStart,
      "validEnd"                                -> this.validEnd,
      "createdDate"                             -> this.createdDate,
      "dictSubscriptionCategoryTypeCode"        -> this.dictSubscriptionCategoryTypeCode,
      "dictSubscriptionCategoryTypeDescription" -> this.dictSubscriptionCategoryTypeDescription,
      "dictSubscriptionCategoryTypeDisplayName" -> this.dictSubscriptionCategoryTypeDisplayName,
      "dictSubscriptionTypeCode"                -> this.dictSubscriptionTypeCode,
      "dictSubscriptionTypeDescription"         -> this.dictSubscriptionTypeDescription,
      "dictSubscriptionTypeDisplayName"         -> this.dictSubscriptionTypeDisplayName,
      "startMonth"                              -> this.startMonth,
      "startYear"                               -> this.startYear,
      "endMonth"                                -> this.endMonth,
      "endYear"                                 -> this.endYear,
      "houseId"                                 -> this.houseId,
      "houseNumber"                             -> this.houseNumber,
    )
  }

  /** Collection-like TableQuery object for table VHouseHasSubscriptions */
  lazy val VHouseHasSubscriptions = new TableQuery(tag => new VHouseHasSubscriptions(tag))

  /**
   * Entity class storing rows of table VHouseMaintenance
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param blockId
   *   Database column block_id SqlType(uuid), Default(None)
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param month
   *   Database column month SqlType(int4), Default(None)
   * @param year
   *   Database column year SqlType(int4), Default(None)
   * @param dictAreaUnitId
   *   Database column dict_area_unit_id SqlType(uuid), Default(None)
   * @param hMAreaUnitsDisplayName
   *   Database column h_m_area_units_display_name SqlType(varchar), Default(None)
   * @param areaUnits
   *   Database column area_units SqlType(uuid), Default(None)
   * @param dictAreaUnitsDisplayName
   *   Database column dict_area_units_display_name SqlType(varchar), Default(None)
   * @param area
   *   Database column area SqlType(varchar), Default(None)
   * @param cost
   *   Database column cost SqlType(numeric), Default(None)
   * @param createdAt
   *   Database column created_at SqlType(timestamp), Default(None)
   * @param updatedAt
   *   Database column updated_at SqlType(timestamp), Default(None)
   * @param totalCost
   *   Database column total_cost SqlType(float8), Default(None)
   */
  case class VHouseMaintenanceRow(
    id: Option[java.util.UUID] = None,
    blockId: Option[java.util.UUID] = None,
    houseId: Option[java.util.UUID] = None,
    month: Option[Int] = None,
    year: Option[Int] = None,
    dictAreaUnitId: Option[java.util.UUID] = None,
    hMAreaUnitsDisplayName: Option[String] = None,
    areaUnits: Option[java.util.UUID] = None,
    dictAreaUnitsDisplayName: Option[String] = None,
    area: Option[String] = None,
    cost: Option[scala.math.BigDecimal] = None,
    createdAt: Option[java.sql.Timestamp] = None,
    updatedAt: Option[java.sql.Timestamp] = None,
    totalCost: Option[Double] = None,
  )

  /** GetResult implicit for fetching VHouseMaintenanceRow objects using plain SQL queries */
  implicit def GetResultVHouseMaintenanceRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[Int]],
    e2: GR[Option[String]],
    e3: GR[Option[scala.math.BigDecimal]],
    e4: GR[Option[java.sql.Timestamp]],
    e5: GR[Option[Double]],
  ): GR[VHouseMaintenanceRow] = GR {
    prs =>
      import prs._
      (VHouseMaintenanceRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[Int],
        <<?[Int],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[scala.math.BigDecimal],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<?[Double],
      ))
  }

  /**
   * Table description of table v_house_maintenance. Objects of this class serve as prototypes for
   * rows in queries.
   */
  class VHouseMaintenance(_tableTag: Tag)
      extends profile.api.Table[VHouseMaintenanceRow](_tableTag, "v_house_maintenance")
      with QueryExtender.HasSortColumns {

    def * = (
      (
        id,
        blockId,
        houseId,
        month,
        year,
        dictAreaUnitId,
        hMAreaUnitsDisplayName,
        areaUnits,
        dictAreaUnitsDisplayName,
        area,
        cost,
        createdAt,
        updatedAt,
        totalCost,
      ),
    ).mapTo[VHouseMaintenanceRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column block_id SqlType(uuid), Default(None) */
    val blockId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("block_id", O.Default(None))

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column month SqlType(int4), Default(None) */
    val month: Rep[Option[Int]] = column[Option[Int]]("month", O.Default(None))

    /** Database column year SqlType(int4), Default(None) */
    val year: Rep[Option[Int]] = column[Option[Int]]("year", O.Default(None))

    /** Database column dict_area_unit_id SqlType(uuid), Default(None) */
    val dictAreaUnitId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_area_unit_id", O.Default(None))

    /** Database column h_m_area_units_display_name SqlType(varchar), Default(None) */
    val hMAreaUnitsDisplayName: Rep[Option[String]] =
      column[Option[String]]("h_m_area_units_display_name", O.Default(None))

    /** Database column area_units SqlType(uuid), Default(None) */
    val areaUnits: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("area_units", O.Default(None))

    /** Database column dict_area_units_display_name SqlType(varchar), Default(None) */
    val dictAreaUnitsDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_area_units_display_name", O.Default(None))

    /** Database column area SqlType(varchar), Default(None) */
    val area: Rep[Option[String]] = column[Option[String]]("area", O.Default(None))

    /** Database column cost SqlType(numeric), Default(None) */
    val cost: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("cost", O.Default(None))

    /** Database column created_at SqlType(timestamp), Default(None) */
    val createdAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_at", O.Default(None))

    /** Database column updated_at SqlType(timestamp), Default(None) */
    val updatedAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("updated_at", O.Default(None))

    /** Database column total_cost SqlType(float8), Default(None) */
    val totalCost: Rep[Option[Double]] = column[Option[Double]]("total_cost", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"                       -> this.id,
      "blockId"                  -> this.blockId,
      "houseId"                  -> this.houseId,
      "month"                    -> this.month,
      "year"                     -> this.year,
      "dictAreaUnitId"           -> this.dictAreaUnitId,
      "hMAreaUnitsDisplayName"   -> this.hMAreaUnitsDisplayName,
      "areaUnits"                -> this.areaUnits,
      "dictAreaUnitsDisplayName" -> this.dictAreaUnitsDisplayName,
      "area"                     -> this.area,
      "cost"                     -> this.cost,
      "createdAt"                -> this.createdAt,
      "updatedAt"                -> this.updatedAt,
      "totalCost"                -> this.totalCost,
    )
  }

  /** Collection-like TableQuery object for table VHouseMaintenance */
  lazy val VHouseMaintenance = new TableQuery(tag => new VHouseMaintenance(tag))

  /**
   * Entity class storing rows of table VLastBilling
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param description
   *   Database column description SqlType(varchar), Default(None)
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param totalBill
   *   Database column total_bill SqlType(numeric), Default(None)
   * @param year
   *   Database column year SqlType(int4), Default(None)
   * @param month
   *   Database column month SqlType(int4), Default(None)
   * @param dateTime
   *   Database column date_time SqlType(timestamp), Default(None)
   * @param rn
   *   Database column rn SqlType(int8), Default(None)
   * @param remainingPayment
   *   Database column remaining_payment SqlType(numeric), Default(None)
   * @param totalReceivedPayment
   *   Database column total_received_payment SqlType(numeric), Default(None)
   * @param lastReceivedPayment
   *   Database column last_received_payment SqlType(numeric), Default(None)
   */
  case class VLastBillingRow(
    id: Option[java.util.UUID] = None,
    description: Option[String] = None,
    houseId: Option[java.util.UUID] = None,
    totalBill: Option[scala.math.BigDecimal] = None,
    year: Option[Int] = None,
    month: Option[Int] = None,
    dateTime: Option[java.sql.Timestamp] = None,
    rn: Option[Long] = None,
    remainingPayment: Option[scala.math.BigDecimal] = None,
    totalReceivedPayment: Option[scala.math.BigDecimal] = None,
    lastReceivedPayment: Option[scala.math.BigDecimal] = None,
  )

  /** GetResult implicit for fetching VLastBillingRow objects using plain SQL queries */
  implicit def GetResultVLastBillingRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[scala.math.BigDecimal]],
    e3: GR[Option[Int]],
    e4: GR[Option[java.sql.Timestamp]],
    e5: GR[Option[Long]],
  ): GR[VLastBillingRow] = GR {
    prs =>
      import prs._
      (VLastBillingRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[scala.math.BigDecimal],
        <<?[Int],
        <<?[Int],
        <<?[java.sql.Timestamp],
        <<?[Long],
        <<?[scala.math.BigDecimal],
        <<?[scala.math.BigDecimal],
        <<?[scala.math.BigDecimal],
      ))
  }

  /**
   * Table description of table v_last_billing. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class VLastBilling(_tableTag: Tag)
      extends profile.api.Table[VLastBillingRow](_tableTag, "v_last_billing")
      with QueryExtender.HasSortColumns {

    def * = (
      (
        id,
        description,
        houseId,
        totalBill,
        year,
        month,
        dateTime,
        rn,
        remainingPayment,
        totalReceivedPayment,
        lastReceivedPayment,
      ),
    ).mapTo[VLastBillingRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column description SqlType(varchar), Default(None) */
    val description: Rep[Option[String]] = column[Option[String]]("description", O.Default(None))

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column total_bill SqlType(numeric), Default(None) */
    val totalBill: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("total_bill", O.Default(None))

    /** Database column year SqlType(int4), Default(None) */
    val year: Rep[Option[Int]] = column[Option[Int]]("year", O.Default(None))

    /** Database column month SqlType(int4), Default(None) */
    val month: Rep[Option[Int]] = column[Option[Int]]("month", O.Default(None))

    /** Database column date_time SqlType(timestamp), Default(None) */
    val dateTime: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("date_time", O.Default(None))

    /** Database column rn SqlType(int8), Default(None) */
    val rn: Rep[Option[Long]] = column[Option[Long]]("rn", O.Default(None))

    /** Database column remaining_payment SqlType(numeric), Default(None) */
    val remainingPayment: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("remaining_payment", O.Default(None))

    /** Database column total_received_payment SqlType(numeric), Default(None) */
    val totalReceivedPayment: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("total_received_payment", O.Default(None))

    /** Database column last_received_payment SqlType(numeric), Default(None) */
    val lastReceivedPayment: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("last_received_payment", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"                   -> this.id,
      "description"          -> this.description,
      "houseId"              -> this.houseId,
      "totalBill"            -> this.totalBill,
      "year"                 -> this.year,
      "month"                -> this.month,
      "dateTime"             -> this.dateTime,
      "rn"                   -> this.rn,
      "remainingPayment"     -> this.remainingPayment,
      "totalReceivedPayment" -> this.totalReceivedPayment,
      "lastReceivedPayment"  -> this.lastReceivedPayment,
    )
  }

  /** Collection-like TableQuery object for table VLastBilling */
  lazy val VLastBilling = new TableQuery(tag => new VLastBilling(tag))

  /**
   * Entity class storing rows of table VMonthlySubscriptions
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param monthlySum
   *   Database column monthly_sum SqlType(numeric), Default(None)
   */
  case class VMonthlySubscriptionsRow(
    houseId: Option[java.util.UUID] = None,
    monthlySum: Option[scala.math.BigDecimal] = None,
  )

  /** GetResult implicit for fetching VMonthlySubscriptionsRow objects using plain SQL queries */
  implicit def GetResultVMonthlySubscriptionsRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[scala.math.BigDecimal]],
  ): GR[VMonthlySubscriptionsRow] = GR {
    prs =>
      import prs._
      (VMonthlySubscriptionsRow.apply _).tupled((<<?[java.util.UUID], <<?[scala.math.BigDecimal]))
  }

  /**
   * Table description of table v_monthly_subscriptions. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class VMonthlySubscriptions(_tableTag: Tag)
      extends profile.api.Table[VMonthlySubscriptionsRow](_tableTag, "v_monthly_subscriptions")
      with QueryExtender.HasSortColumns {
    def * = ((houseId, monthlySum)).mapTo[VMonthlySubscriptionsRow]

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column monthly_sum SqlType(numeric), Default(None) */
    val monthlySum: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("monthly_sum", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "houseId"    -> this.houseId,
      "monthlySum" -> this.monthlySum,
    )
  }

  /** Collection-like TableQuery object for table VMonthlySubscriptions */
  lazy val VMonthlySubscriptions = new TableQuery(tag => new VMonthlySubscriptions(tag))

  /**
   * Entity class storing rows of table VSchedulers
   * @param meetingId
   *   Database column meeting_id SqlType(uuid), Default(None)
   * @param meetingName
   *   Database column meeting_name SqlType(varchar), Length(255,true), Default(None)
   * @param meetingDescription
   *   Database column meeting_description SqlType(text), Default(None)
   * @param meetingStart
   *   Database column meeting_start SqlType(timestamp), Default(None)
   * @param meetingEnd
   *   Database column meeting_end SqlType(timestamp), Default(None)
   * @param recurrenceStart
   *   Database column recurrence_start SqlType(timestamp), Default(None)
   * @param recurrenceEnd
   *   Database column recurrence_end SqlType(timestamp), Default(None)
   * @param recurrenceRule
   *   Database column recurrence_rule SqlType(text), Default(None)
   * @param meetingType
   *   Database column meeting_type SqlType(varchar), Default(None)
   * @param meetingTypeId
   *   Database column meeting_type_id SqlType(uuid), Default(None)
   * @param participants
   *   Database column participants SqlType(json), Default(None)
   */
  case class VSchedulersRow(
    meetingId: Option[java.util.UUID] = None,
    meetingName: Option[String] = None,
    meetingDescription: Option[String] = None,
    meetingStart: Option[java.sql.Timestamp] = None,
    meetingEnd: Option[java.sql.Timestamp] = None,
    recurrenceStart: Option[java.sql.Timestamp] = None,
    recurrenceEnd: Option[java.sql.Timestamp] = None,
    recurrenceRule: Option[String] = None,
    meetingType: Option[String] = None,
    meetingTypeId: Option[java.util.UUID] = None,
    participants: Option[io.circe.Json] = None,
  )

  /** GetResult implicit for fetching VSchedulersRow objects using plain SQL queries */
  implicit def GetResultVSchedulersRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[java.sql.Timestamp]],
    e3: GR[Option[io.circe.Json]],
  ): GR[VSchedulersRow] = GR {
    prs =>
      import prs._
      (VSchedulersRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[io.circe.Json],
      ))
  }

  /**
   * Table description of table v_schedulers. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class VSchedulers(_tableTag: Tag)
      extends profile.api.Table[VSchedulersRow](_tableTag, "v_schedulers")
      with QueryExtender.HasSortColumns {

    def * = (
      (
        meetingId,
        meetingName,
        meetingDescription,
        meetingStart,
        meetingEnd,
        recurrenceStart,
        recurrenceEnd,
        recurrenceRule,
        meetingType,
        meetingTypeId,
        participants,
      ),
    ).mapTo[VSchedulersRow]

    /** Database column meeting_id SqlType(uuid), Default(None) */
    val meetingId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("meeting_id", O.Default(None))

    /** Database column meeting_name SqlType(varchar), Length(255,true), Default(None) */
    val meetingName: Rep[Option[String]] =
      column[Option[String]]("meeting_name", O.Length(255, varying = true), O.Default(None))

    /** Database column meeting_description SqlType(text), Default(None) */
    val meetingDescription: Rep[Option[String]] =
      column[Option[String]]("meeting_description", O.Default(None))

    /** Database column meeting_start SqlType(timestamp), Default(None) */
    val meetingStart: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("meeting_start", O.Default(None))

    /** Database column meeting_end SqlType(timestamp), Default(None) */
    val meetingEnd: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("meeting_end", O.Default(None))

    /** Database column recurrence_start SqlType(timestamp), Default(None) */
    val recurrenceStart: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("recurrence_start", O.Default(None))

    /** Database column recurrence_end SqlType(timestamp), Default(None) */
    val recurrenceEnd: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("recurrence_end", O.Default(None))

    /** Database column recurrence_rule SqlType(text), Default(None) */
    val recurrenceRule: Rep[Option[String]] =
      column[Option[String]]("recurrence_rule", O.Default(None))

    /** Database column meeting_type SqlType(varchar), Default(None) */
    val meetingType: Rep[Option[String]] = column[Option[String]]("meeting_type", O.Default(None))

    /** Database column meeting_type_id SqlType(uuid), Default(None) */
    val meetingTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("meeting_type_id", O.Default(None))

    /** Database column participants SqlType(json), Default(None) */
    val participants: Rep[Option[io.circe.Json]] =
      column[Option[io.circe.Json]]("participants", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "meetingId"          -> this.meetingId,
      "meetingName"        -> this.meetingName,
      "meetingDescription" -> this.meetingDescription,
      "meetingStart"       -> this.meetingStart,
      "meetingEnd"         -> this.meetingEnd,
      "recurrenceStart"    -> this.recurrenceStart,
      "recurrenceEnd"      -> this.recurrenceEnd,
      "recurrenceRule"     -> this.recurrenceRule,
      "meetingType"        -> this.meetingType,
      "meetingTypeId"      -> this.meetingTypeId,
      "participants"       -> this.participants,
    )
  }

  /** Collection-like TableQuery object for table VSchedulers */
  lazy val VSchedulers = new TableQuery(tag => new VSchedulers(tag))

  /**
   * Entity class storing rows of table VSociety
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param title
   *   Database column title SqlType(varchar), Default(None)
   * @param dateOfRegistration
   *   Database column date_of_registration SqlType(timestamp), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(None)
   * @param contactAddresId
   *   Database column contact_addres_id SqlType(uuid), Default(None)
   * @param street1
   *   Database column street1 SqlType(varchar), Default(None)
   * @param street2
   *   Database column street2 SqlType(varchar), Default(None)
   * @param city
   *   Database column city SqlType(varchar), Default(None)
   * @param zipCode
   *   Database column zip_code SqlType(varchar), Default(None)
   * @param dictAddressTypeId
   *   Database column dict_address_type_id SqlType(uuid), Default(None)
   * @param dictAddressTypeCode
   *   Database column dict_address_type_code SqlType(varchar), Default(None)
   * @param dictAddressTypeDescription
   *   Database column dict_address_type_description SqlType(varchar), Default(None)
   * @param dictAddressTypeDisplayName
   *   Database column dict_address_type_display_name SqlType(varchar), Default(None)
   * @param stateId
   *   Database column state_id SqlType(uuid), Default(None)
   * @param stateCode
   *   Database column state_code SqlType(varchar), Default(None)
   * @param stateDisplayName
   *   Database column state_display_name SqlType(varchar), Default(None)
   * @param countryId
   *   Database column country_id SqlType(uuid), Default(None)
   * @param countryCode
   *   Database column country_code SqlType(varchar), Default(None)
   * @param countryDisplayName
   *   Database column country_display_name SqlType(varchar), Default(None)
   * @param phoneId
   *   Database column phone_id SqlType(uuid), Default(None)
   * @param phone
   *   Database column phone SqlType(varchar), Default(None)
   * @param dictPhoneTypeId
   *   Database column dict_phone_type_id SqlType(uuid), Default(None)
   * @param dictPhoneTypeCode
   *   Database column dict_phone_type_code SqlType(varchar), Default(None)
   * @param dictPhoneTypeDescription
   *   Database column dict_phone_type_description SqlType(varchar), Default(None)
   * @param dictPhoneTypeDisplayName
   *   Database column dict_phone_type_display_name SqlType(varchar), Default(None)
   * @param emailId
   *   Database column email_id SqlType(uuid), Default(None)
   * @param email
   *   Database column email SqlType(varchar), Default(None)
   * @param dictEmailTypeId
   *   Database column dict_email_type_id SqlType(uuid), Default(None)
   * @param dictEmailTypeCode
   *   Database column dict_email_type_code SqlType(varchar), Default(None)
   * @param dictEmailTypeDescription
   *   Database column dict_email_type_description SqlType(varchar), Default(None)
   * @param dictEmailTypeDisplayName
   *   Database column dict_email_type_display_name SqlType(varchar), Default(None)
   */
  case class VSocietyRow(
    id: Option[java.util.UUID] = None,
    title: Option[String] = None,
    dateOfRegistration: Option[java.sql.Timestamp] = None,
    active: Option[Boolean] = None,
    contactAddresId: Option[java.util.UUID] = None,
    street1: Option[String] = None,
    street2: Option[String] = None,
    city: Option[String] = None,
    zipCode: Option[String] = None,
    dictAddressTypeId: Option[java.util.UUID] = None,
    dictAddressTypeCode: Option[String] = None,
    dictAddressTypeDescription: Option[String] = None,
    dictAddressTypeDisplayName: Option[String] = None,
    stateId: Option[java.util.UUID] = None,
    stateCode: Option[String] = None,
    stateDisplayName: Option[String] = None,
    countryId: Option[java.util.UUID] = None,
    countryCode: Option[String] = None,
    countryDisplayName: Option[String] = None,
    phoneId: Option[java.util.UUID] = None,
    phone: Option[String] = None,
    dictPhoneTypeId: Option[java.util.UUID] = None,
    dictPhoneTypeCode: Option[String] = None,
    dictPhoneTypeDescription: Option[String] = None,
    dictPhoneTypeDisplayName: Option[String] = None,
    emailId: Option[java.util.UUID] = None,
    email: Option[String] = None,
    dictEmailTypeId: Option[java.util.UUID] = None,
    dictEmailTypeCode: Option[String] = None,
    dictEmailTypeDescription: Option[String] = None,
    dictEmailTypeDisplayName: Option[String] = None,
  )

  /** GetResult implicit for fetching VSocietyRow objects using plain SQL queries */
  implicit def GetResultVSocietyRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[java.sql.Timestamp]],
    e3: GR[Option[Boolean]],
  ): GR[VSocietyRow] = GR {
    prs =>
      import prs._
      VSocietyRow(
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.sql.Timestamp],
        <<?[Boolean],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
      )
  }

  /**
   * Table description of table v_society. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class VSociety(_tableTag: Tag)
      extends profile.api.Table[VSocietyRow](_tableTag, "v_society")
      with QueryExtender.HasSortColumns {

    def * =
      (id :: title :: dateOfRegistration :: active :: contactAddresId :: street1 :: street2 :: city :: zipCode :: dictAddressTypeId :: dictAddressTypeCode :: dictAddressTypeDescription :: dictAddressTypeDisplayName :: stateId :: stateCode :: stateDisplayName :: countryId :: countryCode :: countryDisplayName :: phoneId :: phone :: dictPhoneTypeId :: dictPhoneTypeCode :: dictPhoneTypeDescription :: dictPhoneTypeDisplayName :: emailId :: email :: dictEmailTypeId :: dictEmailTypeCode :: dictEmailTypeDescription :: dictEmailTypeDisplayName :: HNil).mapTo[
        VSocietyRow,
      ]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column title SqlType(varchar), Default(None) */
    val title: Rep[Option[String]] = column[Option[String]]("title", O.Default(None))

    /** Database column date_of_registration SqlType(timestamp), Default(None) */
    val dateOfRegistration: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("date_of_registration", O.Default(None))

    /** Database column active SqlType(bool), Default(None) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(None))

    /** Database column contact_addres_id SqlType(uuid), Default(None) */
    val contactAddresId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("contact_addres_id", O.Default(None))

    /** Database column street1 SqlType(varchar), Default(None) */
    val street1: Rep[Option[String]] = column[Option[String]]("street1", O.Default(None))

    /** Database column street2 SqlType(varchar), Default(None) */
    val street2: Rep[Option[String]] = column[Option[String]]("street2", O.Default(None))

    /** Database column city SqlType(varchar), Default(None) */
    val city: Rep[Option[String]] = column[Option[String]]("city", O.Default(None))

    /** Database column zip_code SqlType(varchar), Default(None) */
    val zipCode: Rep[Option[String]] = column[Option[String]]("zip_code", O.Default(None))

    /** Database column dict_address_type_id SqlType(uuid), Default(None) */
    val dictAddressTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_address_type_id", O.Default(None))

    /** Database column dict_address_type_code SqlType(varchar), Default(None) */
    val dictAddressTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_address_type_code", O.Default(None))

    /** Database column dict_address_type_description SqlType(varchar), Default(None) */
    val dictAddressTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_address_type_description", O.Default(None))

    /** Database column dict_address_type_display_name SqlType(varchar), Default(None) */
    val dictAddressTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_address_type_display_name", O.Default(None))

    /** Database column state_id SqlType(uuid), Default(None) */
    val stateId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("state_id", O.Default(None))

    /** Database column state_code SqlType(varchar), Default(None) */
    val stateCode: Rep[Option[String]] = column[Option[String]]("state_code", O.Default(None))

    /** Database column state_display_name SqlType(varchar), Default(None) */
    val stateDisplayName: Rep[Option[String]] =
      column[Option[String]]("state_display_name", O.Default(None))

    /** Database column country_id SqlType(uuid), Default(None) */
    val countryId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("country_id", O.Default(None))

    /** Database column country_code SqlType(varchar), Default(None) */
    val countryCode: Rep[Option[String]] = column[Option[String]]("country_code", O.Default(None))

    /** Database column country_display_name SqlType(varchar), Default(None) */
    val countryDisplayName: Rep[Option[String]] =
      column[Option[String]]("country_display_name", O.Default(None))

    /** Database column phone_id SqlType(uuid), Default(None) */
    val phoneId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("phone_id", O.Default(None))

    /** Database column phone SqlType(varchar), Default(None) */
    val phone: Rep[Option[String]] = column[Option[String]]("phone", O.Default(None))

    /** Database column dict_phone_type_id SqlType(uuid), Default(None) */
    val dictPhoneTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_phone_type_id", O.Default(None))

    /** Database column dict_phone_type_code SqlType(varchar), Default(None) */
    val dictPhoneTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_phone_type_code", O.Default(None))

    /** Database column dict_phone_type_description SqlType(varchar), Default(None) */
    val dictPhoneTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_phone_type_description", O.Default(None))

    /** Database column dict_phone_type_display_name SqlType(varchar), Default(None) */
    val dictPhoneTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_phone_type_display_name", O.Default(None))

    /** Database column email_id SqlType(uuid), Default(None) */
    val emailId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("email_id", O.Default(None))

    /** Database column email SqlType(varchar), Default(None) */
    val email: Rep[Option[String]] = column[Option[String]]("email", O.Default(None))

    /** Database column dict_email_type_id SqlType(uuid), Default(None) */
    val dictEmailTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_email_type_id", O.Default(None))

    /** Database column dict_email_type_code SqlType(varchar), Default(None) */
    val dictEmailTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_email_type_code", O.Default(None))

    /** Database column dict_email_type_description SqlType(varchar), Default(None) */
    val dictEmailTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_email_type_description", O.Default(None))

    /** Database column dict_email_type_display_name SqlType(varchar), Default(None) */
    val dictEmailTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_email_type_display_name", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"                         -> this.id,
      "title"                      -> this.title,
      "dateOfRegistration"         -> this.dateOfRegistration,
      "active"                     -> this.active,
      "contactAddresId"            -> this.contactAddresId,
      "street1"                    -> this.street1,
      "street2"                    -> this.street2,
      "city"                       -> this.city,
      "zipCode"                    -> this.zipCode,
      "dictAddressTypeId"          -> this.dictAddressTypeId,
      "dictAddressTypeCode"        -> this.dictAddressTypeCode,
      "dictAddressTypeDescription" -> this.dictAddressTypeDescription,
      "dictAddressTypeDisplayName" -> this.dictAddressTypeDisplayName,
      "stateId"                    -> this.stateId,
      "stateCode"                  -> this.stateCode,
      "stateDisplayName"           -> this.stateDisplayName,
      "countryId"                  -> this.countryId,
      "countryCode"                -> this.countryCode,
      "countryDisplayName"         -> this.countryDisplayName,
      "phoneId"                    -> this.phoneId,
      "phone"                      -> this.phone,
      "dictPhoneTypeId"            -> this.dictPhoneTypeId,
      "dictPhoneTypeCode"          -> this.dictPhoneTypeCode,
      "dictPhoneTypeDescription"   -> this.dictPhoneTypeDescription,
      "dictPhoneTypeDisplayName"   -> this.dictPhoneTypeDisplayName,
      "emailId"                    -> this.emailId,
      "email"                      -> this.email,
      "dictEmailTypeId"            -> this.dictEmailTypeId,
      "dictEmailTypeCode"          -> this.dictEmailTypeCode,
      "dictEmailTypeDescription"   -> this.dictEmailTypeDescription,
      "dictEmailTypeDisplayName"   -> this.dictEmailTypeDisplayName,
    )
  }

  /** Collection-like TableQuery object for table VSociety */
  lazy val VSociety = new TableQuery(tag => new VSociety(tag))

  /**
   * Entity class storing rows of table VSocietyHasContactAddress
   * @param societyId
   *   Database column society_id SqlType(uuid), Default(None)
   * @param contactAddresId
   *   Database column contact_addres_id SqlType(uuid), Default(None)
   * @param street1
   *   Database column street1 SqlType(varchar), Default(None)
   * @param street2
   *   Database column street2 SqlType(varchar), Default(None)
   * @param city
   *   Database column city SqlType(varchar), Default(None)
   * @param zipCode
   *   Database column zip_code SqlType(varchar), Default(None)
   * @param isPrimary
   *   Database column is_primary SqlType(bool), Default(None)
   * @param dictAddressTypeId
   *   Database column dict_address_type_id SqlType(uuid), Default(None)
   * @param dictAddressTypeCode
   *   Database column dict_address_type_code SqlType(varchar), Default(None)
   * @param dictAddressTypeDescription
   *   Database column dict_address_type_description SqlType(varchar), Default(None)
   * @param dictAddressTypeDisplayName
   *   Database column dict_address_type_display_name SqlType(varchar), Default(None)
   * @param stateId
   *   Database column state_id SqlType(uuid), Default(None)
   * @param stateCode
   *   Database column state_code SqlType(varchar), Default(None)
   * @param stateDisplayName
   *   Database column state_display_name SqlType(varchar), Default(None)
   * @param countryId
   *   Database column country_id SqlType(uuid), Default(None)
   * @param countryCode
   *   Database column country_code SqlType(varchar), Default(None)
   * @param countryDisplayName
   *   Database column country_display_name SqlType(varchar), Default(None)
   */
  case class VSocietyHasContactAddressRow(
    societyId: Option[java.util.UUID] = None,
    contactAddresId: Option[java.util.UUID] = None,
    street1: Option[String] = None,
    street2: Option[String] = None,
    city: Option[String] = None,
    zipCode: Option[String] = None,
    isPrimary: Option[Boolean] = None,
    dictAddressTypeId: Option[java.util.UUID] = None,
    dictAddressTypeCode: Option[String] = None,
    dictAddressTypeDescription: Option[String] = None,
    dictAddressTypeDisplayName: Option[String] = None,
    stateId: Option[java.util.UUID] = None,
    stateCode: Option[String] = None,
    stateDisplayName: Option[String] = None,
    countryId: Option[java.util.UUID] = None,
    countryCode: Option[String] = None,
    countryDisplayName: Option[String] = None,
  )

  /**
   * GetResult implicit for fetching VSocietyHasContactAddressRow objects using plain SQL queries
   */
  implicit def GetResultVSocietyHasContactAddressRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[Boolean]],
  ): GR[VSocietyHasContactAddressRow] = GR {
    prs =>
      import prs._
      (VSocietyHasContactAddressRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[Boolean],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
      ))
  }

  /**
   * Table description of table v_society_has_contact_address. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class VSocietyHasContactAddress(_tableTag: Tag)
      extends profile.api.Table[VSocietyHasContactAddressRow](
        _tableTag,
        "v_society_has_contact_address",
      )
      with QueryExtender.HasSortColumns {

    def * = (
      (
        societyId,
        contactAddresId,
        street1,
        street2,
        city,
        zipCode,
        isPrimary,
        dictAddressTypeId,
        dictAddressTypeCode,
        dictAddressTypeDescription,
        dictAddressTypeDisplayName,
        stateId,
        stateCode,
        stateDisplayName,
        countryId,
        countryCode,
        countryDisplayName,
      ),
    ).mapTo[VSocietyHasContactAddressRow]

    /** Database column society_id SqlType(uuid), Default(None) */
    val societyId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("society_id", O.Default(None))

    /** Database column contact_addres_id SqlType(uuid), Default(None) */
    val contactAddresId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("contact_addres_id", O.Default(None))

    /** Database column street1 SqlType(varchar), Default(None) */
    val street1: Rep[Option[String]] = column[Option[String]]("street1", O.Default(None))

    /** Database column street2 SqlType(varchar), Default(None) */
    val street2: Rep[Option[String]] = column[Option[String]]("street2", O.Default(None))

    /** Database column city SqlType(varchar), Default(None) */
    val city: Rep[Option[String]] = column[Option[String]]("city", O.Default(None))

    /** Database column zip_code SqlType(varchar), Default(None) */
    val zipCode: Rep[Option[String]] = column[Option[String]]("zip_code", O.Default(None))

    /** Database column is_primary SqlType(bool), Default(None) */
    val isPrimary: Rep[Option[Boolean]] = column[Option[Boolean]]("is_primary", O.Default(None))

    /** Database column dict_address_type_id SqlType(uuid), Default(None) */
    val dictAddressTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_address_type_id", O.Default(None))

    /** Database column dict_address_type_code SqlType(varchar), Default(None) */
    val dictAddressTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_address_type_code", O.Default(None))

    /** Database column dict_address_type_description SqlType(varchar), Default(None) */
    val dictAddressTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_address_type_description", O.Default(None))

    /** Database column dict_address_type_display_name SqlType(varchar), Default(None) */
    val dictAddressTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_address_type_display_name", O.Default(None))

    /** Database column state_id SqlType(uuid), Default(None) */
    val stateId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("state_id", O.Default(None))

    /** Database column state_code SqlType(varchar), Default(None) */
    val stateCode: Rep[Option[String]] = column[Option[String]]("state_code", O.Default(None))

    /** Database column state_display_name SqlType(varchar), Default(None) */
    val stateDisplayName: Rep[Option[String]] =
      column[Option[String]]("state_display_name", O.Default(None))

    /** Database column country_id SqlType(uuid), Default(None) */
    val countryId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("country_id", O.Default(None))

    /** Database column country_code SqlType(varchar), Default(None) */
    val countryCode: Rep[Option[String]] = column[Option[String]]("country_code", O.Default(None))

    /** Database column country_display_name SqlType(varchar), Default(None) */
    val countryDisplayName: Rep[Option[String]] =
      column[Option[String]]("country_display_name", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "societyId"                  -> this.societyId,
      "contactAddresId"            -> this.contactAddresId,
      "street1"                    -> this.street1,
      "street2"                    -> this.street2,
      "city"                       -> this.city,
      "zipCode"                    -> this.zipCode,
      "isPrimary"                  -> this.isPrimary,
      "dictAddressTypeId"          -> this.dictAddressTypeId,
      "dictAddressTypeCode"        -> this.dictAddressTypeCode,
      "dictAddressTypeDescription" -> this.dictAddressTypeDescription,
      "dictAddressTypeDisplayName" -> this.dictAddressTypeDisplayName,
      "stateId"                    -> this.stateId,
      "stateCode"                  -> this.stateCode,
      "stateDisplayName"           -> this.stateDisplayName,
      "countryId"                  -> this.countryId,
      "countryCode"                -> this.countryCode,
      "countryDisplayName"         -> this.countryDisplayName,
    )
  }

  /** Collection-like TableQuery object for table VSocietyHasContactAddress */
  lazy val VSocietyHasContactAddress = new TableQuery(tag => new VSocietyHasContactAddress(tag))

  /**
   * Entity class storing rows of table VSocietyHasContactEmail
   * @param societyId
   *   Database column society_id SqlType(uuid), Default(None)
   * @param emailId
   *   Database column email_id SqlType(uuid), Default(None)
   * @param email
   *   Database column email SqlType(varchar), Default(None)
   * @param isPrimary
   *   Database column is_primary SqlType(bool), Default(None)
   * @param dictEmailTypeId
   *   Database column dict_email_type_id SqlType(uuid), Default(None)
   * @param dictEmailTypeCode
   *   Database column dict_email_type_code SqlType(varchar), Default(None)
   * @param dictEmailTypeDescription
   *   Database column dict_email_type_description SqlType(varchar), Default(None)
   * @param dictEmailTypeDisplayName
   *   Database column dict_email_type_display_name SqlType(varchar), Default(None)
   */
  case class VSocietyHasContactEmailRow(
    societyId: Option[java.util.UUID] = None,
    emailId: Option[java.util.UUID] = None,
    email: Option[String] = None,
    isPrimary: Option[Boolean] = None,
    dictEmailTypeId: Option[java.util.UUID] = None,
    dictEmailTypeCode: Option[String] = None,
    dictEmailTypeDescription: Option[String] = None,
    dictEmailTypeDisplayName: Option[String] = None,
  )

  /** GetResult implicit for fetching VSocietyHasContactEmailRow objects using plain SQL queries */
  implicit def GetResultVSocietyHasContactEmailRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[Boolean]],
  ): GR[VSocietyHasContactEmailRow] = GR {
    prs =>
      import prs._
      (VSocietyHasContactEmailRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[Boolean],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
      ))
  }

  /**
   * Table description of table v_society_has_contact_email. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class VSocietyHasContactEmail(_tableTag: Tag)
      extends profile.api.Table[VSocietyHasContactEmailRow](
        _tableTag,
        "v_society_has_contact_email",
      )
      with QueryExtender.HasSortColumns {

    def * = (
      (
        societyId,
        emailId,
        email,
        isPrimary,
        dictEmailTypeId,
        dictEmailTypeCode,
        dictEmailTypeDescription,
        dictEmailTypeDisplayName,
      ),
    ).mapTo[VSocietyHasContactEmailRow]

    /** Database column society_id SqlType(uuid), Default(None) */
    val societyId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("society_id", O.Default(None))

    /** Database column email_id SqlType(uuid), Default(None) */
    val emailId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("email_id", O.Default(None))

    /** Database column email SqlType(varchar), Default(None) */
    val email: Rep[Option[String]] = column[Option[String]]("email", O.Default(None))

    /** Database column is_primary SqlType(bool), Default(None) */
    val isPrimary: Rep[Option[Boolean]] = column[Option[Boolean]]("is_primary", O.Default(None))

    /** Database column dict_email_type_id SqlType(uuid), Default(None) */
    val dictEmailTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_email_type_id", O.Default(None))

    /** Database column dict_email_type_code SqlType(varchar), Default(None) */
    val dictEmailTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_email_type_code", O.Default(None))

    /** Database column dict_email_type_description SqlType(varchar), Default(None) */
    val dictEmailTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_email_type_description", O.Default(None))

    /** Database column dict_email_type_display_name SqlType(varchar), Default(None) */
    val dictEmailTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_email_type_display_name", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "societyId"                -> this.societyId,
      "emailId"                  -> this.emailId,
      "email"                    -> this.email,
      "isPrimary"                -> this.isPrimary,
      "dictEmailTypeId"          -> this.dictEmailTypeId,
      "dictEmailTypeCode"        -> this.dictEmailTypeCode,
      "dictEmailTypeDescription" -> this.dictEmailTypeDescription,
      "dictEmailTypeDisplayName" -> this.dictEmailTypeDisplayName,
    )
  }

  /** Collection-like TableQuery object for table VSocietyHasContactEmail */
  lazy val VSocietyHasContactEmail = new TableQuery(tag => new VSocietyHasContactEmail(tag))

  /**
   * Entity class storing rows of table VSocietyHasContactPhone
   * @param societyId
   *   Database column society_id SqlType(uuid), Default(None)
   * @param phoneId
   *   Database column phone_id SqlType(uuid), Default(None)
   * @param phone
   *   Database column phone SqlType(varchar), Default(None)
   * @param isPrimary
   *   Database column is_primary SqlType(bool), Default(None)
   * @param dictPhoneTypeId
   *   Database column dict_phone_type_id SqlType(uuid), Default(None)
   * @param dictPhoneTypeCode
   *   Database column dict_phone_type_code SqlType(varchar), Default(None)
   * @param dictPhoneTypeDescription
   *   Database column dict_phone_type_description SqlType(varchar), Default(None)
   * @param dictPhoneTypeDisplayName
   *   Database column dict_phone_type_display_name SqlType(varchar), Default(None)
   */
  case class VSocietyHasContactPhoneRow(
    societyId: Option[java.util.UUID] = None,
    phoneId: Option[java.util.UUID] = None,
    phone: Option[String] = None,
    isPrimary: Option[Boolean] = None,
    dictPhoneTypeId: Option[java.util.UUID] = None,
    dictPhoneTypeCode: Option[String] = None,
    dictPhoneTypeDescription: Option[String] = None,
    dictPhoneTypeDisplayName: Option[String] = None,
  )

  /** GetResult implicit for fetching VSocietyHasContactPhoneRow objects using plain SQL queries */
  implicit def GetResultVSocietyHasContactPhoneRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[Boolean]],
  ): GR[VSocietyHasContactPhoneRow] = GR {
    prs =>
      import prs._
      (VSocietyHasContactPhoneRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[Boolean],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
      ))
  }

  /**
   * Table description of table v_society_has_contact_phone. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class VSocietyHasContactPhone(_tableTag: Tag)
      extends profile.api.Table[VSocietyHasContactPhoneRow](
        _tableTag,
        "v_society_has_contact_phone",
      )
      with QueryExtender.HasSortColumns {

    def * = (
      (
        societyId,
        phoneId,
        phone,
        isPrimary,
        dictPhoneTypeId,
        dictPhoneTypeCode,
        dictPhoneTypeDescription,
        dictPhoneTypeDisplayName,
      ),
    ).mapTo[VSocietyHasContactPhoneRow]

    /** Database column society_id SqlType(uuid), Default(None) */
    val societyId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("society_id", O.Default(None))

    /** Database column phone_id SqlType(uuid), Default(None) */
    val phoneId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("phone_id", O.Default(None))

    /** Database column phone SqlType(varchar), Default(None) */
    val phone: Rep[Option[String]] = column[Option[String]]("phone", O.Default(None))

    /** Database column is_primary SqlType(bool), Default(None) */
    val isPrimary: Rep[Option[Boolean]] = column[Option[Boolean]]("is_primary", O.Default(None))

    /** Database column dict_phone_type_id SqlType(uuid), Default(None) */
    val dictPhoneTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_phone_type_id", O.Default(None))

    /** Database column dict_phone_type_code SqlType(varchar), Default(None) */
    val dictPhoneTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_phone_type_code", O.Default(None))

    /** Database column dict_phone_type_description SqlType(varchar), Default(None) */
    val dictPhoneTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_phone_type_description", O.Default(None))

    /** Database column dict_phone_type_display_name SqlType(varchar), Default(None) */
    val dictPhoneTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_phone_type_display_name", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "societyId"                -> this.societyId,
      "phoneId"                  -> this.phoneId,
      "phone"                    -> this.phone,
      "isPrimary"                -> this.isPrimary,
      "dictPhoneTypeId"          -> this.dictPhoneTypeId,
      "dictPhoneTypeCode"        -> this.dictPhoneTypeCode,
      "dictPhoneTypeDescription" -> this.dictPhoneTypeDescription,
      "dictPhoneTypeDisplayName" -> this.dictPhoneTypeDisplayName,
    )
  }

  /** Collection-like TableQuery object for table VSocietyHasContactPhone */
  lazy val VSocietyHasContactPhone = new TableQuery(tag => new VSocietyHasContactPhone(tag))

  /**
   * Entity class storing rows of table VSubscriptions
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param displayName
   *   Database column display_name SqlType(varchar), Default(None)
   * @param description
   *   Database column description SqlType(varchar), Default(None)
   * @param subscriptionCategory
   *   Database column subscription_category SqlType(uuid), Default(None)
   * @param subscriptionType
   *   Database column subscription_type SqlType(uuid), Default(None)
   * @param amount
   *   Database column amount SqlType(numeric), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(None)
   * @param validStart
   *   Database column valid_start SqlType(date), Default(None)
   * @param validEnd
   *   Database column valid_end SqlType(date), Default(None)
   * @param createdDate
   *   Database column created_date SqlType(timestamp), Default(None)
   * @param dictSubscriptionCategoryTypeCode
   *   Database column dict_subscription_category_type_code SqlType(varchar), Default(None)
   * @param dictSubscriptionCategoryTypeDescription
   *   Database column dict_subscription_category_type_description SqlType(varchar), Default(None)
   * @param dictSubscriptionCategoryTypeDisplayName
   *   Database column dict_subscription_category_type_display_name SqlType(varchar), Default(None)
   * @param dictSubscriptionTypeCode
   *   Database column dict_subscription_type_code SqlType(varchar), Default(None)
   * @param dictSubscriptionTypeDescription
   *   Database column dict_subscription_type_description SqlType(varchar), Default(None)
   * @param dictSubscriptionTypeDisplayName
   *   Database column dict_subscription_type_display_name SqlType(varchar), Default(None)
   * @param startMonth
   *   Database column start_month SqlType(float8), Default(None)
   * @param startYear
   *   Database column start_year SqlType(float8), Default(None)
   * @param endMonth
   *   Database column end_month SqlType(float8), Default(None)
   * @param endYear
   *   Database column end_year SqlType(float8), Default(None)
   */
  case class VSubscriptionsRow(
    id: Option[java.util.UUID] = None,
    displayName: Option[String] = None,
    description: Option[String] = None,
    subscriptionCategory: Option[java.util.UUID] = None,
    subscriptionType: Option[java.util.UUID] = None,
    amount: Option[scala.math.BigDecimal] = None,
    active: Option[Boolean] = None,
    validStart: Option[java.sql.Date] = None,
    validEnd: Option[java.sql.Date] = None,
    createdDate: Option[java.sql.Timestamp] = None,
    dictSubscriptionCategoryTypeCode: Option[String] = None,
    dictSubscriptionCategoryTypeDescription: Option[String] = None,
    dictSubscriptionCategoryTypeDisplayName: Option[String] = None,
    dictSubscriptionTypeCode: Option[String] = None,
    dictSubscriptionTypeDescription: Option[String] = None,
    dictSubscriptionTypeDisplayName: Option[String] = None,
    startMonth: Option[Double] = None,
    startYear: Option[Double] = None,
    endMonth: Option[Double] = None,
    endYear: Option[Double] = None,
  )

  /** GetResult implicit for fetching VSubscriptionsRow objects using plain SQL queries */
  implicit def GetResultVSubscriptionsRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[scala.math.BigDecimal]],
    e3: GR[Option[Boolean]],
    e4: GR[Option[java.sql.Date]],
    e5: GR[Option[java.sql.Timestamp]],
    e6: GR[Option[Double]],
  ): GR[VSubscriptionsRow] = GR {
    prs =>
      import prs._
      (VSubscriptionsRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[scala.math.BigDecimal],
        <<?[Boolean],
        <<?[java.sql.Date],
        <<?[java.sql.Date],
        <<?[java.sql.Timestamp],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[Double],
        <<?[Double],
        <<?[Double],
        <<?[Double],
      ))
  }

  /**
   * Table description of table v_subscriptions. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class VSubscriptions(_tableTag: Tag)
      extends profile.api.Table[VSubscriptionsRow](_tableTag, "v_subscriptions")
      with QueryExtender.HasSortColumns {

    def * = (
      (
        id,
        displayName,
        description,
        subscriptionCategory,
        subscriptionType,
        amount,
        active,
        validStart,
        validEnd,
        createdDate,
        dictSubscriptionCategoryTypeCode,
        dictSubscriptionCategoryTypeDescription,
        dictSubscriptionCategoryTypeDisplayName,
        dictSubscriptionTypeCode,
        dictSubscriptionTypeDescription,
        dictSubscriptionTypeDisplayName,
        startMonth,
        startYear,
        endMonth,
        endYear,
      ),
    ).mapTo[VSubscriptionsRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column display_name SqlType(varchar), Default(None) */
    val displayName: Rep[Option[String]] = column[Option[String]]("display_name", O.Default(None))

    /** Database column description SqlType(varchar), Default(None) */
    val description: Rep[Option[String]] = column[Option[String]]("description", O.Default(None))

    /** Database column subscription_category SqlType(uuid), Default(None) */
    val subscriptionCategory: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("subscription_category", O.Default(None))

    /** Database column subscription_type SqlType(uuid), Default(None) */
    val subscriptionType: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("subscription_type", O.Default(None))

    /** Database column amount SqlType(numeric), Default(None) */
    val amount: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("amount", O.Default(None))

    /** Database column active SqlType(bool), Default(None) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(None))

    /** Database column valid_start SqlType(date), Default(None) */
    val validStart: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("valid_start", O.Default(None))

    /** Database column valid_end SqlType(date), Default(None) */
    val validEnd: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("valid_end", O.Default(None))

    /** Database column created_date SqlType(timestamp), Default(None) */
    val createdDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_date", O.Default(None))

    /** Database column dict_subscription_category_type_code SqlType(varchar), Default(None) */
    val dictSubscriptionCategoryTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_category_type_code", O.Default(None))

    /**
     * Database column dict_subscription_category_type_description SqlType(varchar), Default(None)
     */
    val dictSubscriptionCategoryTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_category_type_description", O.Default(None))

    /**
     * Database column dict_subscription_category_type_display_name SqlType(varchar), Default(None)
     */
    val dictSubscriptionCategoryTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_category_type_display_name", O.Default(None))

    /** Database column dict_subscription_type_code SqlType(varchar), Default(None) */
    val dictSubscriptionTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_type_code", O.Default(None))

    /** Database column dict_subscription_type_description SqlType(varchar), Default(None) */
    val dictSubscriptionTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_type_description", O.Default(None))

    /** Database column dict_subscription_type_display_name SqlType(varchar), Default(None) */
    val dictSubscriptionTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_subscription_type_display_name", O.Default(None))

    /** Database column start_month SqlType(float8), Default(None) */
    val startMonth: Rep[Option[Double]] = column[Option[Double]]("start_month", O.Default(None))

    /** Database column start_year SqlType(float8), Default(None) */
    val startYear: Rep[Option[Double]] = column[Option[Double]]("start_year", O.Default(None))

    /** Database column end_month SqlType(float8), Default(None) */
    val endMonth: Rep[Option[Double]] = column[Option[Double]]("end_month", O.Default(None))

    /** Database column end_year SqlType(float8), Default(None) */
    val endYear: Rep[Option[Double]] = column[Option[Double]]("end_year", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"                                      -> this.id,
      "displayName"                             -> this.displayName,
      "description"                             -> this.description,
      "subscriptionCategory"                    -> this.subscriptionCategory,
      "subscriptionType"                        -> this.subscriptionType,
      "amount"                                  -> this.amount,
      "active"                                  -> this.active,
      "validStart"                              -> this.validStart,
      "validEnd"                                -> this.validEnd,
      "createdDate"                             -> this.createdDate,
      "dictSubscriptionCategoryTypeCode"        -> this.dictSubscriptionCategoryTypeCode,
      "dictSubscriptionCategoryTypeDescription" -> this.dictSubscriptionCategoryTypeDescription,
      "dictSubscriptionCategoryTypeDisplayName" -> this.dictSubscriptionCategoryTypeDisplayName,
      "dictSubscriptionTypeCode"                -> this.dictSubscriptionTypeCode,
      "dictSubscriptionTypeDescription"         -> this.dictSubscriptionTypeDescription,
      "dictSubscriptionTypeDisplayName"         -> this.dictSubscriptionTypeDisplayName,
      "startMonth"                              -> this.startMonth,
      "startYear"                               -> this.startYear,
      "endMonth"                                -> this.endMonth,
      "endYear"                                 -> this.endYear,
    )
  }

  /** Collection-like TableQuery object for table VSubscriptions */
  lazy val VSubscriptions = new TableQuery(tag => new VSubscriptions(tag))

  /**
   * Entity class storing rows of table VUser
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid), Default(None)
   * @param personId
   *   Database column person_id SqlType(uuid), Default(None)
   * @param username
   *   Database column username SqlType(varchar), Default(None)
   * @param email
   *   Database column email SqlType(varchar), Default(None)
   * @param phone
   *   Database column phone SqlType(varchar), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(None)
   * @param title
   *   Database column title SqlType(varchar), Default(None)
   * @param firstName
   *   Database column first_name SqlType(varchar), Default(None)
   * @param middleName
   *   Database column middle_name SqlType(varchar), Default(None)
   * @param lastName
   *   Database column last_name SqlType(varchar), Default(None)
   * @param suffix
   *   Database column suffix SqlType(varchar), Default(None)
   * @param credentials
   *   Database column credentials SqlType(varchar), Default(None)
   * @param dictGenderId
   *   Database column dict_gender_id SqlType(uuid), Default(None)
   * @param genderDescription
   *   Database column gender_description SqlType(varchar), Default(None)
   * @param genderDisplayName
   *   Database column gender_display_name SqlType(varchar), Default(None)
   * @param genderCode
   *   Database column gender_code SqlType(varchar), Default(None)
   * @param dictEducationLevelId
   *   Database column dict_education_level_id SqlType(uuid), Default(None)
   * @param educationLevelDescription
   *   Database column education_level_description SqlType(varchar), Default(None)
   * @param educationLevelDisplayName
   *   Database column education_level_display_name SqlType(varchar), Default(None)
   * @param educationLevelCode
   *   Database column education_level_code SqlType(varchar), Default(None)
   * @param dictEthnicityId
   *   Database column dict_ethnicity_id SqlType(uuid), Default(None)
   * @param ethnicityDisplayName
   *   Database column ethnicity_display_name SqlType(varchar), Default(None)
   * @param ethnicityDescription
   *   Database column ethnicity_description SqlType(varchar), Default(None)
   * @param ethnicityCode
   *   Database column ethnicity_code SqlType(varchar), Default(None)
   * @param dictRaceId
   *   Database column dict_race_id SqlType(uuid), Default(None)
   * @param raceDisplayName
   *   Database column race_display_name SqlType(varchar), Default(None)
   * @param raceDescription
   *   Database column race_description SqlType(varchar), Default(None)
   * @param raceCode
   *   Database column race_code SqlType(varchar), Default(None)
   * @param dictMaritalStatusId
   *   Database column dict_marital_status_id SqlType(uuid), Default(None)
   * @param maritalStatusDisplayName
   *   Database column marital_status_display_name SqlType(varchar), Default(None)
   * @param maritalStatusDescription
   *   Database column marital_status_description SqlType(varchar), Default(None)
   * @param maritalStatusCode
   *   Database column marital_status_code SqlType(varchar), Default(None)
   * @param dateOfBirth
   *   Database column date_of_birth SqlType(date), Default(None)
   * @param street1
   *   Database column street1 SqlType(varchar), Default(None)
   * @param street2
   *   Database column street2 SqlType(varchar), Default(None)
   * @param city
   *   Database column city SqlType(varchar), Default(None)
   * @param dictStateId
   *   Database column dict_state_id SqlType(uuid), Default(None)
   * @param dictStateCode
   *   Database column dict_state_code SqlType(varchar), Default(None)
   * @param dictStateDisplayName
   *   Database column dict_state_display_name SqlType(varchar), Default(None)
   * @param zipCode
   *   Database column zip_code SqlType(varchar), Default(None)
   * @param dictCountryId
   *   Database column dict_country_id SqlType(uuid), Default(None)
   * @param dictCountryCode
   *   Database column dict_country_code SqlType(varchar), Default(None)
   * @param dictCountryDisplayName
   *   Database column dict_country_display_name SqlType(varchar), Default(None)
   * @param locked
   *   Database column locked SqlType(bool), Default(None)
   */
  case class VUserRow(
    userRoleId: Option[java.util.UUID] = None,
    personId: Option[java.util.UUID] = None,
    username: Option[String] = None,
    email: Option[String] = None,
    phone: Option[String] = None,
    active: Option[Boolean] = None,
    title: Option[String] = None,
    firstName: Option[String] = None,
    middleName: Option[String] = None,
    lastName: Option[String] = None,
    suffix: Option[String] = None,
    credentials: Option[String] = None,
    dictGenderId: Option[java.util.UUID] = None,
    genderDescription: Option[String] = None,
    genderDisplayName: Option[String] = None,
    genderCode: Option[String] = None,
    dictEducationLevelId: Option[java.util.UUID] = None,
    educationLevelDescription: Option[String] = None,
    educationLevelDisplayName: Option[String] = None,
    educationLevelCode: Option[String] = None,
    dictEthnicityId: Option[java.util.UUID] = None,
    ethnicityDisplayName: Option[String] = None,
    ethnicityDescription: Option[String] = None,
    ethnicityCode: Option[String] = None,
    dictRaceId: Option[java.util.UUID] = None,
    raceDisplayName: Option[String] = None,
    raceDescription: Option[String] = None,
    raceCode: Option[String] = None,
    dictMaritalStatusId: Option[java.util.UUID] = None,
    maritalStatusDisplayName: Option[String] = None,
    maritalStatusDescription: Option[String] = None,
    maritalStatusCode: Option[String] = None,
    dateOfBirth: Option[java.sql.Date] = None,
    street1: Option[String] = None,
    street2: Option[String] = None,
    city: Option[String] = None,
    dictStateId: Option[java.util.UUID] = None,
    dictStateCode: Option[String] = None,
    dictStateDisplayName: Option[String] = None,
    zipCode: Option[String] = None,
    dictCountryId: Option[java.util.UUID] = None,
    dictCountryCode: Option[String] = None,
    dictCountryDisplayName: Option[String] = None,
    locked: Option[Boolean] = None,
  )

  /** GetResult implicit for fetching VUserRow objects using plain SQL queries */
  implicit def GetResultVUserRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[Boolean]],
    e3: GR[Option[java.sql.Date]],
  ): GR[VUserRow] = GR {
    prs =>
      import prs._
      VUserRow(
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[Boolean],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.sql.Date],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[Boolean],
      )
  }

  /**
   * Table description of table v_user. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class VUser(_tableTag: Tag)
      extends profile.api.Table[VUserRow](_tableTag, "v_user")
      with QueryExtender.HasSortColumns {

    def * =
      (userRoleId :: personId :: username :: email :: phone :: active :: title :: firstName :: middleName :: lastName :: suffix :: credentials :: dictGenderId :: genderDescription :: genderDisplayName :: genderCode :: dictEducationLevelId :: educationLevelDescription :: educationLevelDisplayName :: educationLevelCode :: dictEthnicityId :: ethnicityDisplayName :: ethnicityDescription :: ethnicityCode :: dictRaceId :: raceDisplayName :: raceDescription :: raceCode :: dictMaritalStatusId :: maritalStatusDisplayName :: maritalStatusDescription :: maritalStatusCode :: dateOfBirth :: street1 :: street2 :: city :: dictStateId :: dictStateCode :: dictStateDisplayName :: zipCode :: dictCountryId :: dictCountryCode :: dictCountryDisplayName :: locked :: HNil).mapTo[
        VUserRow,
      ]

    /** Database column user_role_id SqlType(uuid), Default(None) */
    val userRoleId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("user_role_id", O.Default(None))

    /** Database column person_id SqlType(uuid), Default(None) */
    val personId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("person_id", O.Default(None))

    /** Database column username SqlType(varchar), Default(None) */
    val username: Rep[Option[String]] = column[Option[String]]("username", O.Default(None))

    /** Database column email SqlType(varchar), Default(None) */
    val email: Rep[Option[String]] = column[Option[String]]("email", O.Default(None))

    /** Database column phone SqlType(varchar), Default(None) */
    val phone: Rep[Option[String]] = column[Option[String]]("phone", O.Default(None))

    /** Database column active SqlType(bool), Default(None) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(None))

    /** Database column title SqlType(varchar), Default(None) */
    val title: Rep[Option[String]] = column[Option[String]]("title", O.Default(None))

    /** Database column first_name SqlType(varchar), Default(None) */
    val firstName: Rep[Option[String]] = column[Option[String]]("first_name", O.Default(None))

    /** Database column middle_name SqlType(varchar), Default(None) */
    val middleName: Rep[Option[String]] = column[Option[String]]("middle_name", O.Default(None))

    /** Database column last_name SqlType(varchar), Default(None) */
    val lastName: Rep[Option[String]] = column[Option[String]]("last_name", O.Default(None))

    /** Database column suffix SqlType(varchar), Default(None) */
    val suffix: Rep[Option[String]] = column[Option[String]]("suffix", O.Default(None))

    /** Database column credentials SqlType(varchar), Default(None) */
    val credentials: Rep[Option[String]] = column[Option[String]]("credentials", O.Default(None))

    /** Database column dict_gender_id SqlType(uuid), Default(None) */
    val dictGenderId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_gender_id", O.Default(None))

    /** Database column gender_description SqlType(varchar), Default(None) */
    val genderDescription: Rep[Option[String]] =
      column[Option[String]]("gender_description", O.Default(None))

    /** Database column gender_display_name SqlType(varchar), Default(None) */
    val genderDisplayName: Rep[Option[String]] =
      column[Option[String]]("gender_display_name", O.Default(None))

    /** Database column gender_code SqlType(varchar), Default(None) */
    val genderCode: Rep[Option[String]] = column[Option[String]]("gender_code", O.Default(None))

    /** Database column dict_education_level_id SqlType(uuid), Default(None) */
    val dictEducationLevelId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_education_level_id", O.Default(None))

    /** Database column education_level_description SqlType(varchar), Default(None) */
    val educationLevelDescription: Rep[Option[String]] =
      column[Option[String]]("education_level_description", O.Default(None))

    /** Database column education_level_display_name SqlType(varchar), Default(None) */
    val educationLevelDisplayName: Rep[Option[String]] =
      column[Option[String]]("education_level_display_name", O.Default(None))

    /** Database column education_level_code SqlType(varchar), Default(None) */
    val educationLevelCode: Rep[Option[String]] =
      column[Option[String]]("education_level_code", O.Default(None))

    /** Database column dict_ethnicity_id SqlType(uuid), Default(None) */
    val dictEthnicityId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_ethnicity_id", O.Default(None))

    /** Database column ethnicity_display_name SqlType(varchar), Default(None) */
    val ethnicityDisplayName: Rep[Option[String]] =
      column[Option[String]]("ethnicity_display_name", O.Default(None))

    /** Database column ethnicity_description SqlType(varchar), Default(None) */
    val ethnicityDescription: Rep[Option[String]] =
      column[Option[String]]("ethnicity_description", O.Default(None))

    /** Database column ethnicity_code SqlType(varchar), Default(None) */
    val ethnicityCode: Rep[Option[String]] =
      column[Option[String]]("ethnicity_code", O.Default(None))

    /** Database column dict_race_id SqlType(uuid), Default(None) */
    val dictRaceId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_race_id", O.Default(None))

    /** Database column race_display_name SqlType(varchar), Default(None) */
    val raceDisplayName: Rep[Option[String]] =
      column[Option[String]]("race_display_name", O.Default(None))

    /** Database column race_description SqlType(varchar), Default(None) */
    val raceDescription: Rep[Option[String]] =
      column[Option[String]]("race_description", O.Default(None))

    /** Database column race_code SqlType(varchar), Default(None) */
    val raceCode: Rep[Option[String]] = column[Option[String]]("race_code", O.Default(None))

    /** Database column dict_marital_status_id SqlType(uuid), Default(None) */
    val dictMaritalStatusId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_marital_status_id", O.Default(None))

    /** Database column marital_status_display_name SqlType(varchar), Default(None) */
    val maritalStatusDisplayName: Rep[Option[String]] =
      column[Option[String]]("marital_status_display_name", O.Default(None))

    /** Database column marital_status_description SqlType(varchar), Default(None) */
    val maritalStatusDescription: Rep[Option[String]] =
      column[Option[String]]("marital_status_description", O.Default(None))

    /** Database column marital_status_code SqlType(varchar), Default(None) */
    val maritalStatusCode: Rep[Option[String]] =
      column[Option[String]]("marital_status_code", O.Default(None))

    /** Database column date_of_birth SqlType(date), Default(None) */
    val dateOfBirth: Rep[Option[java.sql.Date]] =
      column[Option[java.sql.Date]]("date_of_birth", O.Default(None))

    /** Database column street1 SqlType(varchar), Default(None) */
    val street1: Rep[Option[String]] = column[Option[String]]("street1", O.Default(None))

    /** Database column street2 SqlType(varchar), Default(None) */
    val street2: Rep[Option[String]] = column[Option[String]]("street2", O.Default(None))

    /** Database column city SqlType(varchar), Default(None) */
    val city: Rep[Option[String]] = column[Option[String]]("city", O.Default(None))

    /** Database column dict_state_id SqlType(uuid), Default(None) */
    val dictStateId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_state_id", O.Default(None))

    /** Database column dict_state_code SqlType(varchar), Default(None) */
    val dictStateCode: Rep[Option[String]] =
      column[Option[String]]("dict_state_code", O.Default(None))

    /** Database column dict_state_display_name SqlType(varchar), Default(None) */
    val dictStateDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_state_display_name", O.Default(None))

    /** Database column zip_code SqlType(varchar), Default(None) */
    val zipCode: Rep[Option[String]] = column[Option[String]]("zip_code", O.Default(None))

    /** Database column dict_country_id SqlType(uuid), Default(None) */
    val dictCountryId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_country_id", O.Default(None))

    /** Database column dict_country_code SqlType(varchar), Default(None) */
    val dictCountryCode: Rep[Option[String]] =
      column[Option[String]]("dict_country_code", O.Default(None))

    /** Database column dict_country_display_name SqlType(varchar), Default(None) */
    val dictCountryDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_country_display_name", O.Default(None))

    /** Database column locked SqlType(bool), Default(None) */
    val locked: Rep[Option[Boolean]] = column[Option[Boolean]]("locked", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "userRoleId"                -> this.userRoleId,
      "personId"                  -> this.personId,
      "username"                  -> this.username,
      "email"                     -> this.email,
      "phone"                     -> this.phone,
      "active"                    -> this.active,
      "title"                     -> this.title,
      "firstName"                 -> this.firstName,
      "middleName"                -> this.middleName,
      "lastName"                  -> this.lastName,
      "suffix"                    -> this.suffix,
      "credentials"               -> this.credentials,
      "dictGenderId"              -> this.dictGenderId,
      "genderDescription"         -> this.genderDescription,
      "genderDisplayName"         -> this.genderDisplayName,
      "genderCode"                -> this.genderCode,
      "dictEducationLevelId"      -> this.dictEducationLevelId,
      "educationLevelDescription" -> this.educationLevelDescription,
      "educationLevelDisplayName" -> this.educationLevelDisplayName,
      "educationLevelCode"        -> this.educationLevelCode,
      "dictEthnicityId"           -> this.dictEthnicityId,
      "ethnicityDisplayName"      -> this.ethnicityDisplayName,
      "ethnicityDescription"      -> this.ethnicityDescription,
      "ethnicityCode"             -> this.ethnicityCode,
      "dictRaceId"                -> this.dictRaceId,
      "raceDisplayName"           -> this.raceDisplayName,
      "raceDescription"           -> this.raceDescription,
      "raceCode"                  -> this.raceCode,
      "dictMaritalStatusId"       -> this.dictMaritalStatusId,
      "maritalStatusDisplayName"  -> this.maritalStatusDisplayName,
      "maritalStatusDescription"  -> this.maritalStatusDescription,
      "maritalStatusCode"         -> this.maritalStatusCode,
      "dateOfBirth"               -> this.dateOfBirth,
      "street1"                   -> this.street1,
      "street2"                   -> this.street2,
      "city"                      -> this.city,
      "dictStateId"               -> this.dictStateId,
      "dictStateCode"             -> this.dictStateCode,
      "dictStateDisplayName"      -> this.dictStateDisplayName,
      "zipCode"                   -> this.zipCode,
      "dictCountryId"             -> this.dictCountryId,
      "dictCountryCode"           -> this.dictCountryCode,
      "dictCountryDisplayName"    -> this.dictCountryDisplayName,
      "locked"                    -> this.locked,
    )
  }

  /** Collection-like TableQuery object for table VUser */
  lazy val VUser = new TableQuery(tag => new VUser(tag))

  /**
   * Entity class storing rows of table VUserRoleHasContactAddress
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid), Default(None)
   * @param personId
   *   Database column person_id SqlType(uuid), Default(None)
   * @param contactAddresId
   *   Database column contact_addres_id SqlType(uuid), Default(None)
   * @param street1
   *   Database column street1 SqlType(varchar), Default(None)
   * @param street2
   *   Database column street2 SqlType(varchar), Default(None)
   * @param city
   *   Database column city SqlType(varchar), Default(None)
   * @param zipCode
   *   Database column zip_code SqlType(varchar), Default(None)
   * @param isPrimary
   *   Database column is_primary SqlType(bool), Default(None)
   * @param dictAddressTypeId
   *   Database column dict_address_type_id SqlType(uuid), Default(None)
   * @param dictAddressTypeCode
   *   Database column dict_address_type_code SqlType(varchar), Default(None)
   * @param dictAddressTypeDescription
   *   Database column dict_address_type_description SqlType(varchar), Default(None)
   * @param dictAddressTypeDisplayName
   *   Database column dict_address_type_display_name SqlType(varchar), Default(None)
   * @param stateId
   *   Database column state_id SqlType(uuid), Default(None)
   * @param stateCode
   *   Database column state_code SqlType(varchar), Default(None)
   * @param stateDisplayName
   *   Database column state_display_name SqlType(varchar), Default(None)
   * @param countryId
   *   Database column country_id SqlType(uuid), Default(None)
   * @param countryCode
   *   Database column country_code SqlType(varchar), Default(None)
   * @param countryDisplayName
   *   Database column country_display_name SqlType(varchar), Default(None)
   */
  case class VUserRoleHasContactAddressRow(
    userRoleId: Option[java.util.UUID] = None,
    personId: Option[java.util.UUID] = None,
    contactAddresId: Option[java.util.UUID] = None,
    street1: Option[String] = None,
    street2: Option[String] = None,
    city: Option[String] = None,
    zipCode: Option[String] = None,
    isPrimary: Option[Boolean] = None,
    dictAddressTypeId: Option[java.util.UUID] = None,
    dictAddressTypeCode: Option[String] = None,
    dictAddressTypeDescription: Option[String] = None,
    dictAddressTypeDisplayName: Option[String] = None,
    stateId: Option[java.util.UUID] = None,
    stateCode: Option[String] = None,
    stateDisplayName: Option[String] = None,
    countryId: Option[java.util.UUID] = None,
    countryCode: Option[String] = None,
    countryDisplayName: Option[String] = None,
  )

  /**
   * GetResult implicit for fetching VUserRoleHasContactAddressRow objects using plain SQL queries
   */
  implicit def GetResultVUserRoleHasContactAddressRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[Boolean]],
  ): GR[VUserRoleHasContactAddressRow] = GR {
    prs =>
      import prs._
      (VUserRoleHasContactAddressRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[Boolean],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
      ))
  }

  /**
   * Table description of table v_user_role_has_contact_address. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class VUserRoleHasContactAddress(_tableTag: Tag)
      extends profile.api.Table[VUserRoleHasContactAddressRow](
        _tableTag,
        "v_user_role_has_contact_address",
      )
      with QueryExtender.HasSortColumns {

    def * = (
      (
        userRoleId,
        personId,
        contactAddresId,
        street1,
        street2,
        city,
        zipCode,
        isPrimary,
        dictAddressTypeId,
        dictAddressTypeCode,
        dictAddressTypeDescription,
        dictAddressTypeDisplayName,
        stateId,
        stateCode,
        stateDisplayName,
        countryId,
        countryCode,
        countryDisplayName,
      ),
    ).mapTo[VUserRoleHasContactAddressRow]

    /** Database column user_role_id SqlType(uuid), Default(None) */
    val userRoleId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("user_role_id", O.Default(None))

    /** Database column person_id SqlType(uuid), Default(None) */
    val personId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("person_id", O.Default(None))

    /** Database column contact_addres_id SqlType(uuid), Default(None) */
    val contactAddresId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("contact_addres_id", O.Default(None))

    /** Database column street1 SqlType(varchar), Default(None) */
    val street1: Rep[Option[String]] = column[Option[String]]("street1", O.Default(None))

    /** Database column street2 SqlType(varchar), Default(None) */
    val street2: Rep[Option[String]] = column[Option[String]]("street2", O.Default(None))

    /** Database column city SqlType(varchar), Default(None) */
    val city: Rep[Option[String]] = column[Option[String]]("city", O.Default(None))

    /** Database column zip_code SqlType(varchar), Default(None) */
    val zipCode: Rep[Option[String]] = column[Option[String]]("zip_code", O.Default(None))

    /** Database column is_primary SqlType(bool), Default(None) */
    val isPrimary: Rep[Option[Boolean]] = column[Option[Boolean]]("is_primary", O.Default(None))

    /** Database column dict_address_type_id SqlType(uuid), Default(None) */
    val dictAddressTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_address_type_id", O.Default(None))

    /** Database column dict_address_type_code SqlType(varchar), Default(None) */
    val dictAddressTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_address_type_code", O.Default(None))

    /** Database column dict_address_type_description SqlType(varchar), Default(None) */
    val dictAddressTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_address_type_description", O.Default(None))

    /** Database column dict_address_type_display_name SqlType(varchar), Default(None) */
    val dictAddressTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_address_type_display_name", O.Default(None))

    /** Database column state_id SqlType(uuid), Default(None) */
    val stateId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("state_id", O.Default(None))

    /** Database column state_code SqlType(varchar), Default(None) */
    val stateCode: Rep[Option[String]] = column[Option[String]]("state_code", O.Default(None))

    /** Database column state_display_name SqlType(varchar), Default(None) */
    val stateDisplayName: Rep[Option[String]] =
      column[Option[String]]("state_display_name", O.Default(None))

    /** Database column country_id SqlType(uuid), Default(None) */
    val countryId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("country_id", O.Default(None))

    /** Database column country_code SqlType(varchar), Default(None) */
    val countryCode: Rep[Option[String]] = column[Option[String]]("country_code", O.Default(None))

    /** Database column country_display_name SqlType(varchar), Default(None) */
    val countryDisplayName: Rep[Option[String]] =
      column[Option[String]]("country_display_name", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "userRoleId"                 -> this.userRoleId,
      "personId"                   -> this.personId,
      "contactAddresId"            -> this.contactAddresId,
      "street1"                    -> this.street1,
      "street2"                    -> this.street2,
      "city"                       -> this.city,
      "zipCode"                    -> this.zipCode,
      "isPrimary"                  -> this.isPrimary,
      "dictAddressTypeId"          -> this.dictAddressTypeId,
      "dictAddressTypeCode"        -> this.dictAddressTypeCode,
      "dictAddressTypeDescription" -> this.dictAddressTypeDescription,
      "dictAddressTypeDisplayName" -> this.dictAddressTypeDisplayName,
      "stateId"                    -> this.stateId,
      "stateCode"                  -> this.stateCode,
      "stateDisplayName"           -> this.stateDisplayName,
      "countryId"                  -> this.countryId,
      "countryCode"                -> this.countryCode,
      "countryDisplayName"         -> this.countryDisplayName,
    )
  }

  /** Collection-like TableQuery object for table VUserRoleHasContactAddress */
  lazy val VUserRoleHasContactAddress = new TableQuery(tag => new VUserRoleHasContactAddress(tag))

  /**
   * Entity class storing rows of table VUserRoleHasContactEmail
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid), Default(None)
   * @param personId
   *   Database column person_id SqlType(uuid), Default(None)
   * @param emailId
   *   Database column email_id SqlType(uuid), Default(None)
   * @param email
   *   Database column email SqlType(varchar), Default(None)
   * @param isPrimary
   *   Database column is_primary SqlType(bool), Default(None)
   * @param dictEmailTypeId
   *   Database column dict_email_type_id SqlType(uuid), Default(None)
   * @param dictEmailTypeCode
   *   Database column dict_email_type_code SqlType(varchar), Default(None)
   * @param dictEmailTypeDescription
   *   Database column dict_email_type_description SqlType(varchar), Default(None)
   * @param dictEmailTypeDisplayName
   *   Database column dict_email_type_display_name SqlType(varchar), Default(None)
   */
  case class VUserRoleHasContactEmailRow(
    userRoleId: Option[java.util.UUID] = None,
    personId: Option[java.util.UUID] = None,
    emailId: Option[java.util.UUID] = None,
    email: Option[String] = None,
    isPrimary: Option[Boolean] = None,
    dictEmailTypeId: Option[java.util.UUID] = None,
    dictEmailTypeCode: Option[String] = None,
    dictEmailTypeDescription: Option[String] = None,
    dictEmailTypeDisplayName: Option[String] = None,
  )

  /** GetResult implicit for fetching VUserRoleHasContactEmailRow objects using plain SQL queries */
  implicit def GetResultVUserRoleHasContactEmailRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[Boolean]],
  ): GR[VUserRoleHasContactEmailRow] = GR {
    prs =>
      import prs._
      (VUserRoleHasContactEmailRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[Boolean],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
      ))
  }

  /**
   * Table description of table v_user_role_has_contact_email. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class VUserRoleHasContactEmail(_tableTag: Tag)
      extends profile.api.Table[VUserRoleHasContactEmailRow](
        _tableTag,
        "v_user_role_has_contact_email",
      )
      with QueryExtender.HasSortColumns {

    def * = (
      (
        userRoleId,
        personId,
        emailId,
        email,
        isPrimary,
        dictEmailTypeId,
        dictEmailTypeCode,
        dictEmailTypeDescription,
        dictEmailTypeDisplayName,
      ),
    ).mapTo[VUserRoleHasContactEmailRow]

    /** Database column user_role_id SqlType(uuid), Default(None) */
    val userRoleId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("user_role_id", O.Default(None))

    /** Database column person_id SqlType(uuid), Default(None) */
    val personId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("person_id", O.Default(None))

    /** Database column email_id SqlType(uuid), Default(None) */
    val emailId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("email_id", O.Default(None))

    /** Database column email SqlType(varchar), Default(None) */
    val email: Rep[Option[String]] = column[Option[String]]("email", O.Default(None))

    /** Database column is_primary SqlType(bool), Default(None) */
    val isPrimary: Rep[Option[Boolean]] = column[Option[Boolean]]("is_primary", O.Default(None))

    /** Database column dict_email_type_id SqlType(uuid), Default(None) */
    val dictEmailTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_email_type_id", O.Default(None))

    /** Database column dict_email_type_code SqlType(varchar), Default(None) */
    val dictEmailTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_email_type_code", O.Default(None))

    /** Database column dict_email_type_description SqlType(varchar), Default(None) */
    val dictEmailTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_email_type_description", O.Default(None))

    /** Database column dict_email_type_display_name SqlType(varchar), Default(None) */
    val dictEmailTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_email_type_display_name", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "userRoleId"               -> this.userRoleId,
      "personId"                 -> this.personId,
      "emailId"                  -> this.emailId,
      "email"                    -> this.email,
      "isPrimary"                -> this.isPrimary,
      "dictEmailTypeId"          -> this.dictEmailTypeId,
      "dictEmailTypeCode"        -> this.dictEmailTypeCode,
      "dictEmailTypeDescription" -> this.dictEmailTypeDescription,
      "dictEmailTypeDisplayName" -> this.dictEmailTypeDisplayName,
    )
  }

  /** Collection-like TableQuery object for table VUserRoleHasContactEmail */
  lazy val VUserRoleHasContactEmail = new TableQuery(tag => new VUserRoleHasContactEmail(tag))

  /**
   * Entity class storing rows of table VUserRoleHasContactPhone
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid), Default(None)
   * @param personId
   *   Database column person_id SqlType(uuid), Default(None)
   * @param phoneId
   *   Database column phone_id SqlType(uuid), Default(None)
   * @param phone
   *   Database column phone SqlType(varchar), Default(None)
   * @param isPrimary
   *   Database column is_primary SqlType(bool), Default(None)
   * @param dictPhoneTypeId
   *   Database column dict_phone_type_id SqlType(uuid), Default(None)
   * @param dictPhoneTypeCode
   *   Database column dict_phone_type_code SqlType(varchar), Default(None)
   * @param dictPhoneTypeDescription
   *   Database column dict_phone_type_description SqlType(varchar), Default(None)
   * @param dictPhoneTypeDisplayName
   *   Database column dict_phone_type_display_name SqlType(varchar), Default(None)
   */
  case class VUserRoleHasContactPhoneRow(
    userRoleId: Option[java.util.UUID] = None,
    personId: Option[java.util.UUID] = None,
    phoneId: Option[java.util.UUID] = None,
    phone: Option[String] = None,
    isPrimary: Option[Boolean] = None,
    dictPhoneTypeId: Option[java.util.UUID] = None,
    dictPhoneTypeCode: Option[String] = None,
    dictPhoneTypeDescription: Option[String] = None,
    dictPhoneTypeDisplayName: Option[String] = None,
  )

  /** GetResult implicit for fetching VUserRoleHasContactPhoneRow objects using plain SQL queries */
  implicit def GetResultVUserRoleHasContactPhoneRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
    e2: GR[Option[Boolean]],
  ): GR[VUserRoleHasContactPhoneRow] = GR {
    prs =>
      import prs._
      (VUserRoleHasContactPhoneRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[Boolean],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[String],
      ))
  }

  /**
   * Table description of table v_user_role_has_contact_phone. Objects of this class serve as
   * prototypes for rows in queries.
   */
  class VUserRoleHasContactPhone(_tableTag: Tag)
      extends profile.api.Table[VUserRoleHasContactPhoneRow](
        _tableTag,
        "v_user_role_has_contact_phone",
      )
      with QueryExtender.HasSortColumns {

    def * = (
      (
        userRoleId,
        personId,
        phoneId,
        phone,
        isPrimary,
        dictPhoneTypeId,
        dictPhoneTypeCode,
        dictPhoneTypeDescription,
        dictPhoneTypeDisplayName,
      ),
    ).mapTo[VUserRoleHasContactPhoneRow]

    /** Database column user_role_id SqlType(uuid), Default(None) */
    val userRoleId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("user_role_id", O.Default(None))

    /** Database column person_id SqlType(uuid), Default(None) */
    val personId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("person_id", O.Default(None))

    /** Database column phone_id SqlType(uuid), Default(None) */
    val phoneId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("phone_id", O.Default(None))

    /** Database column phone SqlType(varchar), Default(None) */
    val phone: Rep[Option[String]] = column[Option[String]]("phone", O.Default(None))

    /** Database column is_primary SqlType(bool), Default(None) */
    val isPrimary: Rep[Option[Boolean]] = column[Option[Boolean]]("is_primary", O.Default(None))

    /** Database column dict_phone_type_id SqlType(uuid), Default(None) */
    val dictPhoneTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_phone_type_id", O.Default(None))

    /** Database column dict_phone_type_code SqlType(varchar), Default(None) */
    val dictPhoneTypeCode: Rep[Option[String]] =
      column[Option[String]]("dict_phone_type_code", O.Default(None))

    /** Database column dict_phone_type_description SqlType(varchar), Default(None) */
    val dictPhoneTypeDescription: Rep[Option[String]] =
      column[Option[String]]("dict_phone_type_description", O.Default(None))

    /** Database column dict_phone_type_display_name SqlType(varchar), Default(None) */
    val dictPhoneTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_phone_type_display_name", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "userRoleId"               -> this.userRoleId,
      "personId"                 -> this.personId,
      "phoneId"                  -> this.phoneId,
      "phone"                    -> this.phone,
      "isPrimary"                -> this.isPrimary,
      "dictPhoneTypeId"          -> this.dictPhoneTypeId,
      "dictPhoneTypeCode"        -> this.dictPhoneTypeCode,
      "dictPhoneTypeDescription" -> this.dictPhoneTypeDescription,
      "dictPhoneTypeDisplayName" -> this.dictPhoneTypeDisplayName,
    )
  }

  /** Collection-like TableQuery object for table VUserRoleHasContactPhone */
  lazy val VUserRoleHasContactPhone = new TableQuery(tag => new VUserRoleHasContactPhone(tag))

  /**
   * Entity class storing rows of table VUserRolePermissions
   * @param userRoleId
   *   Database column user_role_id SqlType(uuid), Default(None)
   * @param permissionGroupId
   *   Database column permission_group_id SqlType(uuid), Default(None)
   * @param permissionGroupCode
   *   Database column permission_group_code SqlType(varchar), Default(None)
   * @param permissionGroupDisplayName
   *   Database column permission_group_display_name SqlType(varchar), Default(None)
   * @param permissionId
   *   Database column permission_id SqlType(uuid), Default(None)
   * @param permissionCode
   *   Database column permission_code SqlType(varchar), Default(None)
   * @param permissionDisplayName
   *   Database column permission_display_name SqlType(varchar), Default(None)
   */
  case class VUserRolePermissionsRow(
    userRoleId: Option[java.util.UUID] = None,
    permissionGroupId: Option[java.util.UUID] = None,
    permissionGroupCode: Option[String] = None,
    permissionGroupDisplayName: Option[String] = None,
    permissionId: Option[java.util.UUID] = None,
    permissionCode: Option[String] = None,
    permissionDisplayName: Option[String] = None,
  )

  /** GetResult implicit for fetching VUserRolePermissionsRow objects using plain SQL queries */
  implicit def GetResultVUserRolePermissionsRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[String]],
  ): GR[VUserRolePermissionsRow] = GR {
    prs =>
      import prs._
      (VUserRolePermissionsRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
      ))
  }

  /**
   * Table description of table v_user_role_permissions. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class VUserRolePermissions(_tableTag: Tag)
      extends profile.api.Table[VUserRolePermissionsRow](_tableTag, "v_user_role_permissions")
      with QueryExtender.HasSortColumns {

    def * = (
      (
        userRoleId,
        permissionGroupId,
        permissionGroupCode,
        permissionGroupDisplayName,
        permissionId,
        permissionCode,
        permissionDisplayName,
      ),
    ).mapTo[VUserRolePermissionsRow]

    /** Database column user_role_id SqlType(uuid), Default(None) */
    val userRoleId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("user_role_id", O.Default(None))

    /** Database column permission_group_id SqlType(uuid), Default(None) */
    val permissionGroupId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("permission_group_id", O.Default(None))

    /** Database column permission_group_code SqlType(varchar), Default(None) */
    val permissionGroupCode: Rep[Option[String]] =
      column[Option[String]]("permission_group_code", O.Default(None))

    /** Database column permission_group_display_name SqlType(varchar), Default(None) */
    val permissionGroupDisplayName: Rep[Option[String]] =
      column[Option[String]]("permission_group_display_name", O.Default(None))

    /** Database column permission_id SqlType(uuid), Default(None) */
    val permissionId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("permission_id", O.Default(None))

    /** Database column permission_code SqlType(varchar), Default(None) */
    val permissionCode: Rep[Option[String]] =
      column[Option[String]]("permission_code", O.Default(None))

    /** Database column permission_display_name SqlType(varchar), Default(None) */
    val permissionDisplayName: Rep[Option[String]] =
      column[Option[String]]("permission_display_name", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "userRoleId"                 -> this.userRoleId,
      "permissionGroupId"          -> this.permissionGroupId,
      "permissionGroupCode"        -> this.permissionGroupCode,
      "permissionGroupDisplayName" -> this.permissionGroupDisplayName,
      "permissionId"               -> this.permissionId,
      "permissionCode"             -> this.permissionCode,
      "permissionDisplayName"      -> this.permissionDisplayName,
    )
  }

  /** Collection-like TableQuery object for table VUserRolePermissions */
  lazy val VUserRolePermissions = new TableQuery(tag => new VUserRolePermissions(tag))

  /**
   * Entity class storing rows of table VUserTasks
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param taskId
   *   Database column task_id SqlType(uuid), Default(None)
   * @param userId
   *   Database column user_id SqlType(uuid), Default(None)
   * @param startDate
   *   Database column start_date SqlType(timestamp), Default(None)
   * @param endDate
   *   Database column end_date SqlType(timestamp), Default(None)
   * @param dictWorkStatusId
   *   Database column dict_work_status_id SqlType(uuid), Default(None)
   * @param dictWorkStatusDisplayName
   *   Database column dict_work_status_display_name SqlType(varchar), Default(None)
   * @param dictWorkStatusDescription
   *   Database column dict_work_status_description SqlType(varchar), Default(None)
   * @param approvedBy
   *   Database column approved_by SqlType(uuid), Default(None)
   * @param active
   *   Database column active SqlType(bool), Default(None)
   * @param createdAt
   *   Database column created_at SqlType(timestamp), Default(None)
   * @param displayName
   *   Database column display_name SqlType(varchar), Default(None)
   * @param description
   *   Database column description SqlType(varchar), Default(None)
   * @param workTypeId
   *   Database column work_type_id SqlType(uuid), Default(None)
   * @param workTypeDisplayName
   *   Database column work_type_display_name SqlType(varchar), Default(None)
   * @param workTypeDescription
   *   Database column work_type_description SqlType(varchar), Default(None)
   * @param workDurationId
   *   Database column work_duration_id SqlType(uuid), Default(None)
   * @param workDurationDisplayName
   *   Database column work_duration_display_name SqlType(varchar), Default(None)
   * @param workDurationDescription
   *   Database column work_duration_description SqlType(varchar), Default(None)
   * @param assignedUserId
   *   Database column assigned_user_id SqlType(uuid), Default(None)
   * @param assignedUser
   *   Database column assigned_user SqlType(varchar), Default(None)
   * @param approverUserId
   *   Database column approver_user_id SqlType(uuid), Default(None)
   * @param approverUser
   *   Database column approver_user SqlType(varchar), Default(None)
   * @param workApprovalStatusId
   *   Database column work_approval_status_id SqlType(uuid), Default(None)
   * @param workApprovalStatusDisplayName
   *   Database column work_approval_status_display_name SqlType(varchar), Default(None)
   * @param workApprovalStatusDescription
   *   Database column work_approval_status_description SqlType(varchar), Default(None)
   * @param taskTrackingId
   *   Database column task_tracking_id SqlType(uuid), Default(None)
   * @param blockId
   *   Database column block_id SqlType(uuid), Default(None)
   */
  case class VUserTasksRow(
    id: Option[java.util.UUID] = None,
    taskId: Option[java.util.UUID] = None,
    userId: Option[java.util.UUID] = None,
    startDate: Option[java.sql.Timestamp] = None,
    endDate: Option[java.sql.Timestamp] = None,
    dictWorkStatusId: Option[java.util.UUID] = None,
    dictWorkStatusDisplayName: Option[String] = None,
    dictWorkStatusDescription: Option[String] = None,
    approvedBy: Option[java.util.UUID] = None,
    active: Option[Boolean] = None,
    createdAt: Option[java.sql.Timestamp] = None,
    displayName: Option[String] = None,
    description: Option[String] = None,
    workTypeId: Option[java.util.UUID] = None,
    workTypeDisplayName: Option[String] = None,
    workTypeDescription: Option[String] = None,
    workDurationId: Option[java.util.UUID] = None,
    workDurationDisplayName: Option[String] = None,
    workDurationDescription: Option[String] = None,
    assignedUserId: Option[java.util.UUID] = None,
    assignedUser: Option[String] = None,
    approverUserId: Option[java.util.UUID] = None,
    approverUser: Option[String] = None,
    workApprovalStatusId: Option[java.util.UUID] = None,
    workApprovalStatusDisplayName: Option[String] = None,
    workApprovalStatusDescription: Option[String] = None,
    taskTrackingId: Option[java.util.UUID] = None,
    blockId: Option[java.util.UUID] = None,
  )

  /** GetResult implicit for fetching VUserTasksRow objects using plain SQL queries */
  implicit def GetResultVUserTasksRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[java.sql.Timestamp]],
    e2: GR[Option[String]],
    e3: GR[Option[Boolean]],
  ): GR[VUserTasksRow] = GR {
    prs =>
      import prs._
      VUserTasksRow(
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[Boolean],
        <<?[java.sql.Timestamp],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[java.util.UUID],
        <<?[String],
        <<?[String],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
      )
  }

  /**
   * Table description of table v_user_tasks. Objects of this class serve as prototypes for rows in
   * queries.
   */
  class VUserTasks(_tableTag: Tag)
      extends profile.api.Table[VUserTasksRow](_tableTag, "v_user_tasks")
      with QueryExtender.HasSortColumns {

    def * =
      (id :: taskId :: userId :: startDate :: endDate :: dictWorkStatusId :: dictWorkStatusDisplayName :: dictWorkStatusDescription :: approvedBy :: active :: createdAt :: displayName :: description :: workTypeId :: workTypeDisplayName :: workTypeDescription :: workDurationId :: workDurationDisplayName :: workDurationDescription :: assignedUserId :: assignedUser :: approverUserId :: approverUser :: workApprovalStatusId :: workApprovalStatusDisplayName :: workApprovalStatusDescription :: taskTrackingId :: blockId :: HNil).mapTo[
        VUserTasksRow,
      ]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column task_id SqlType(uuid), Default(None) */
    val taskId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("task_id", O.Default(None))

    /** Database column user_id SqlType(uuid), Default(None) */
    val userId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("user_id", O.Default(None))

    /** Database column start_date SqlType(timestamp), Default(None) */
    val startDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("start_date", O.Default(None))

    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Database column dict_work_status_id SqlType(uuid), Default(None) */
    val dictWorkStatusId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("dict_work_status_id", O.Default(None))

    /** Database column dict_work_status_display_name SqlType(varchar), Default(None) */
    val dictWorkStatusDisplayName: Rep[Option[String]] =
      column[Option[String]]("dict_work_status_display_name", O.Default(None))

    /** Database column dict_work_status_description SqlType(varchar), Default(None) */
    val dictWorkStatusDescription: Rep[Option[String]] =
      column[Option[String]]("dict_work_status_description", O.Default(None))

    /** Database column approved_by SqlType(uuid), Default(None) */
    val approvedBy: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("approved_by", O.Default(None))

    /** Database column active SqlType(bool), Default(None) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(None))

    /** Database column created_at SqlType(timestamp), Default(None) */
    val createdAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("created_at", O.Default(None))

    /** Database column display_name SqlType(varchar), Default(None) */
    val displayName: Rep[Option[String]] = column[Option[String]]("display_name", O.Default(None))

    /** Database column description SqlType(varchar), Default(None) */
    val description: Rep[Option[String]] = column[Option[String]]("description", O.Default(None))

    /** Database column work_type_id SqlType(uuid), Default(None) */
    val workTypeId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("work_type_id", O.Default(None))

    /** Database column work_type_display_name SqlType(varchar), Default(None) */
    val workTypeDisplayName: Rep[Option[String]] =
      column[Option[String]]("work_type_display_name", O.Default(None))

    /** Database column work_type_description SqlType(varchar), Default(None) */
    val workTypeDescription: Rep[Option[String]] =
      column[Option[String]]("work_type_description", O.Default(None))

    /** Database column work_duration_id SqlType(uuid), Default(None) */
    val workDurationId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("work_duration_id", O.Default(None))

    /** Database column work_duration_display_name SqlType(varchar), Default(None) */
    val workDurationDisplayName: Rep[Option[String]] =
      column[Option[String]]("work_duration_display_name", O.Default(None))

    /** Database column work_duration_description SqlType(varchar), Default(None) */
    val workDurationDescription: Rep[Option[String]] =
      column[Option[String]]("work_duration_description", O.Default(None))

    /** Database column assigned_user_id SqlType(uuid), Default(None) */
    val assignedUserId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("assigned_user_id", O.Default(None))

    /** Database column assigned_user SqlType(varchar), Default(None) */
    val assignedUser: Rep[Option[String]] = column[Option[String]]("assigned_user", O.Default(None))

    /** Database column approver_user_id SqlType(uuid), Default(None) */
    val approverUserId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("approver_user_id", O.Default(None))

    /** Database column approver_user SqlType(varchar), Default(None) */
    val approverUser: Rep[Option[String]] = column[Option[String]]("approver_user", O.Default(None))

    /** Database column work_approval_status_id SqlType(uuid), Default(None) */
    val workApprovalStatusId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("work_approval_status_id", O.Default(None))

    /** Database column work_approval_status_display_name SqlType(varchar), Default(None) */
    val workApprovalStatusDisplayName: Rep[Option[String]] =
      column[Option[String]]("work_approval_status_display_name", O.Default(None))

    /** Database column work_approval_status_description SqlType(varchar), Default(None) */
    val workApprovalStatusDescription: Rep[Option[String]] =
      column[Option[String]]("work_approval_status_description", O.Default(None))

    /** Database column task_tracking_id SqlType(uuid), Default(None) */
    val taskTrackingId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("task_tracking_id", O.Default(None))

    /** Database column block_id SqlType(uuid), Default(None) */
    val blockId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("block_id", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"                            -> this.id,
      "taskId"                        -> this.taskId,
      "userId"                        -> this.userId,
      "startDate"                     -> this.startDate,
      "endDate"                       -> this.endDate,
      "dictWorkStatusId"              -> this.dictWorkStatusId,
      "dictWorkStatusDisplayName"     -> this.dictWorkStatusDisplayName,
      "dictWorkStatusDescription"     -> this.dictWorkStatusDescription,
      "approvedBy"                    -> this.approvedBy,
      "active"                        -> this.active,
      "createdAt"                     -> this.createdAt,
      "displayName"                   -> this.displayName,
      "description"                   -> this.description,
      "workTypeId"                    -> this.workTypeId,
      "workTypeDisplayName"           -> this.workTypeDisplayName,
      "workTypeDescription"           -> this.workTypeDescription,
      "workDurationId"                -> this.workDurationId,
      "workDurationDisplayName"       -> this.workDurationDisplayName,
      "workDurationDescription"       -> this.workDurationDescription,
      "assignedUserId"                -> this.assignedUserId,
      "assignedUser"                  -> this.assignedUser,
      "approverUserId"                -> this.approverUserId,
      "approverUser"                  -> this.approverUser,
      "workApprovalStatusId"          -> this.workApprovalStatusId,
      "workApprovalStatusDisplayName" -> this.workApprovalStatusDisplayName,
      "workApprovalStatusDescription" -> this.workApprovalStatusDescription,
      "taskTrackingId"                -> this.taskTrackingId,
      "blockId"                       -> this.blockId,
    )
  }

  /** Collection-like TableQuery object for table VUserTasks */
  lazy val VUserTasks = new TableQuery(tag => new VUserTasks(tag))

  /**
   * Entity class storing rows of table VWaterReadings
   * @param id
   *   Database column id SqlType(uuid), Default(None)
   * @param number
   *   Database column number SqlType(int4), Default(None)
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param blockId
   *   Database column block_id SqlType(uuid), Default(None)
   * @param costPerMl
   *   Database column cost_per_ml SqlType(numeric), Default(None)
   * @param globalCostPerMl
   *   Database column global_cost_per_ml SqlType(numeric), Default(None)
   * @param month
   *   Database column month SqlType(int4), Default(None)
   * @param year
   *   Database column year SqlType(int4), Default(None)
   * @param createAt
   *   Database column create_at SqlType(timestamp), Default(None)
   * @param updatedAt
   *   Database column updated_at SqlType(timestamp), Default(None)
   * @param isOverride
   *   Database column is_override SqlType(bool), Default(None)
   * @param reading
   *   Database column reading SqlType(numeric), Default(None)
   * @param previousReading
   *   Database column previous_reading SqlType(numeric), Default(None)
   * @param consumption
   *   Database column consumption SqlType(numeric), Default(None)
   * @param waterBill
   *   Database column water_bill SqlType(numeric), Default(None)
   */
  case class VWaterReadingsRow(
    id: Option[java.util.UUID] = None,
    number: Option[Int] = None,
    houseId: Option[java.util.UUID] = None,
    blockId: Option[java.util.UUID] = None,
    costPerMl: Option[scala.math.BigDecimal] = None,
    globalCostPerMl: Option[scala.math.BigDecimal] = None,
    month: Option[Int] = None,
    year: Option[Int] = None,
    createAt: Option[java.sql.Timestamp] = None,
    updatedAt: Option[java.sql.Timestamp] = None,
    isOverride: Option[Boolean] = None,
    reading: Option[scala.math.BigDecimal] = None,
    previousReading: Option[scala.math.BigDecimal] = None,
    consumption: Option[scala.math.BigDecimal] = None,
    waterBill: Option[scala.math.BigDecimal] = None,
  )

  /** GetResult implicit for fetching VWaterReadingsRow objects using plain SQL queries */
  implicit def GetResultVWaterReadingsRow(implicit
    e0: GR[Option[java.util.UUID]],
    e1: GR[Option[Int]],
    e2: GR[Option[scala.math.BigDecimal]],
    e3: GR[Option[java.sql.Timestamp]],
    e4: GR[Option[Boolean]],
  ): GR[VWaterReadingsRow] = GR {
    prs =>
      import prs._
      (VWaterReadingsRow.apply _).tupled((
        <<?[java.util.UUID],
        <<?[Int],
        <<?[java.util.UUID],
        <<?[java.util.UUID],
        <<?[scala.math.BigDecimal],
        <<?[scala.math.BigDecimal],
        <<?[Int],
        <<?[Int],
        <<?[java.sql.Timestamp],
        <<?[java.sql.Timestamp],
        <<?[Boolean],
        <<?[scala.math.BigDecimal],
        <<?[scala.math.BigDecimal],
        <<?[scala.math.BigDecimal],
        <<?[scala.math.BigDecimal],
      ))
  }

  /**
   * Table description of table v_water_readings. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class VWaterReadings(_tableTag: Tag)
      extends profile.api.Table[VWaterReadingsRow](_tableTag, "v_water_readings")
      with QueryExtender.HasSortColumns {

    def * = (
      (
        id,
        number,
        houseId,
        blockId,
        costPerMl,
        globalCostPerMl,
        month,
        year,
        createAt,
        updatedAt,
        isOverride,
        reading,
        previousReading,
        consumption,
        waterBill,
      ),
    ).mapTo[VWaterReadingsRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))

    /** Database column number SqlType(int4), Default(None) */
    val number: Rep[Option[Int]] = column[Option[Int]]("number", O.Default(None))

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column block_id SqlType(uuid), Default(None) */
    val blockId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("block_id", O.Default(None))

    /** Database column cost_per_ml SqlType(numeric), Default(None) */
    val costPerMl: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("cost_per_ml", O.Default(None))

    /** Database column global_cost_per_ml SqlType(numeric), Default(None) */
    val globalCostPerMl: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("global_cost_per_ml", O.Default(None))

    /** Database column month SqlType(int4), Default(None) */
    val month: Rep[Option[Int]] = column[Option[Int]]("month", O.Default(None))

    /** Database column year SqlType(int4), Default(None) */
    val year: Rep[Option[Int]] = column[Option[Int]]("year", O.Default(None))

    /** Database column create_at SqlType(timestamp), Default(None) */
    val createAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("create_at", O.Default(None))

    /** Database column updated_at SqlType(timestamp), Default(None) */
    val updatedAt: Rep[Option[java.sql.Timestamp]] =
      column[Option[java.sql.Timestamp]]("updated_at", O.Default(None))

    /** Database column is_override SqlType(bool), Default(None) */
    val isOverride: Rep[Option[Boolean]] = column[Option[Boolean]]("is_override", O.Default(None))

    /** Database column reading SqlType(numeric), Default(None) */
    val reading: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("reading", O.Default(None))

    /** Database column previous_reading SqlType(numeric), Default(None) */
    val previousReading: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("previous_reading", O.Default(None))

    /** Database column consumption SqlType(numeric), Default(None) */
    val consumption: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("consumption", O.Default(None))

    /** Database column water_bill SqlType(numeric), Default(None) */
    val waterBill: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("water_bill", O.Default(None))

    override val sortColumns: Map[String, Rep[_]] = Map(
      "id"              -> this.id,
      "number"          -> this.number,
      "houseId"         -> this.houseId,
      "blockId"         -> this.blockId,
      "costPerMl"       -> this.costPerMl,
      "globalCostPerMl" -> this.globalCostPerMl,
      "month"           -> this.month,
      "year"            -> this.year,
      "createAt"        -> this.createAt,
      "updatedAt"       -> this.updatedAt,
      "isOverride"      -> this.isOverride,
      "reading"         -> this.reading,
      "previousReading" -> this.previousReading,
      "consumption"     -> this.consumption,
      "waterBill"       -> this.waterBill,
    )
  }

  /** Collection-like TableQuery object for table VWaterReadings */
  lazy val VWaterReadings = new TableQuery(tag => new VWaterReadings(tag))

  /**
   * Entity class storing rows of table WaterReadings
   * @param id
   *   Database column id SqlType(uuid)
   * @param houseId
   *   Database column house_id SqlType(uuid)
   * @param month
   *   Database column month SqlType(int4)
   * @param year
   *   Database column year SqlType(int4)
   * @param reading
   *   Database column reading SqlType(numeric), Default(0)
   * @param overrideReading
   *   Database column override_reading SqlType(numeric), Default(None)
   * @param costPerMl
   *   Database column cost_per_ml SqlType(numeric), Default(None)
   * @param updatedAt
   *   Database column updated_at SqlType(timestamp)
   * @param createAt
   *   Database column create_at SqlType(timestamp)
   */
  case class WaterReadingsRow(
    id: java.util.UUID,
    houseId: java.util.UUID,
    month: Int,
    year: Int,
    reading: scala.math.BigDecimal = scala.math.BigDecimal("0"),
    overrideReading: Option[scala.math.BigDecimal] = None,
    costPerMl: Option[scala.math.BigDecimal] = None,
    updatedAt: java.sql.Timestamp,
    createAt: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching WaterReadingsRow objects using plain SQL queries */
  implicit def GetResultWaterReadingsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Int],
    e2: GR[scala.math.BigDecimal],
    e3: GR[Option[scala.math.BigDecimal]],
    e4: GR[java.sql.Timestamp],
  ): GR[WaterReadingsRow] = GR {
    prs =>
      import prs._
      (WaterReadingsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<[Int],
        <<[Int],
        <<[scala.math.BigDecimal],
        <<?[scala.math.BigDecimal],
        <<?[scala.math.BigDecimal],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table water_readings. Objects of this class serve as prototypes for rows
   * in queries.
   */
  class WaterReadings(_tableTag: Tag)
      extends profile.api.Table[WaterReadingsRow](_tableTag, "water_readings") {

    def * = (
      (
        id,
        houseId,
        month,
        year,
        reading,
        overrideReading,
        costPerMl,
        updatedAt,
        createAt,
      ),
    ).mapTo[WaterReadingsRow]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(houseId),
        Rep.Some(month),
        Rep.Some(year),
        Rep.Some(reading),
        overrideReading,
        costPerMl,
        Rep.Some(updatedAt),
        Rep.Some(createAt),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (WaterReadingsRow.apply _).tupled((
            _1.get,
            _2.get,
            _3.get,
            _4.get,
            _5.get,
            _6,
            _7,
            _8.get,
            _9.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid) */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id")

    /** Database column house_id SqlType(uuid) */
    val houseId: Rep[java.util.UUID] = column[java.util.UUID]("house_id")

    /** Database column month SqlType(int4) */
    val month: Rep[Int] = column[Int]("month")

    /** Database column year SqlType(int4) */
    val year: Rep[Int] = column[Int]("year")

    /** Database column reading SqlType(numeric), Default(0) */
    val reading: Rep[scala.math.BigDecimal] =
      column[scala.math.BigDecimal]("reading", O.Default(scala.math.BigDecimal("0")))

    /** Database column override_reading SqlType(numeric), Default(None) */
    val overrideReading: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("override_reading", O.Default(None))

    /** Database column cost_per_ml SqlType(numeric), Default(None) */
    val costPerMl: Rep[Option[scala.math.BigDecimal]] =
      column[Option[scala.math.BigDecimal]]("cost_per_ml", O.Default(None))

    /** Database column updated_at SqlType(timestamp) */
    val updatedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_at")

    /** Database column create_at SqlType(timestamp) */
    val createAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("create_at")

    /** Primary key of WaterReadings (database name pk_water_readings) */
    val pk = primaryKey("pk_water_readings", (id, houseId, month, year))

    /** Foreign key referencing House (database name water_readings_house_id_fkey) */
    lazy val houseFk = foreignKey("water_readings_house_id_fkey", houseId, House)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table WaterReadings */
  lazy val WaterReadings = new TableQuery(tag => new WaterReadings(tag))

  /**
   * Entity class storing rows of table WaterReadingsSettings
   * @param id
   *   Database column id SqlType(uuid)
   * @param blockId
   *   Database column block_id SqlType(uuid)
   * @param houseId
   *   Database column house_id SqlType(uuid), Default(None)
   * @param month
   *   Database column month SqlType(int4)
   * @param year
   *   Database column year SqlType(int4)
   * @param costPerMl
   *   Database column cost_per_ml SqlType(numeric)
   * @param updatedAt
   *   Database column updated_at SqlType(timestamp)
   * @param createdAt
   *   Database column created_at SqlType(timestamp)
   */
  case class WaterReadingsSettingsRow(
    id: java.util.UUID,
    blockId: java.util.UUID,
    houseId: Option[java.util.UUID] = None,
    month: Int,
    year: Int,
    costPerMl: scala.math.BigDecimal,
    updatedAt: java.sql.Timestamp,
    createdAt: java.sql.Timestamp,
  )

  /** GetResult implicit for fetching WaterReadingsSettingsRow objects using plain SQL queries */
  implicit def GetResultWaterReadingsSettingsRow(implicit
    e0: GR[java.util.UUID],
    e1: GR[Option[java.util.UUID]],
    e2: GR[Int],
    e3: GR[scala.math.BigDecimal],
    e4: GR[java.sql.Timestamp],
  ): GR[WaterReadingsSettingsRow] = GR {
    prs =>
      import prs._
      (WaterReadingsSettingsRow.apply _).tupled((
        <<[java.util.UUID],
        <<[java.util.UUID],
        <<?[java.util.UUID],
        <<[Int],
        <<[Int],
        <<[scala.math.BigDecimal],
        <<[java.sql.Timestamp],
        <<[java.sql.Timestamp],
      ))
  }

  /**
   * Table description of table water_readings_settings. Objects of this class serve as prototypes
   * for rows in queries.
   */
  class WaterReadingsSettings(_tableTag: Tag)
      extends profile.api.Table[WaterReadingsSettingsRow](_tableTag, "water_readings_settings") {

    def * = ((id, blockId, houseId, month, year, costPerMl, updatedAt, createdAt)).mapTo[
      WaterReadingsSettingsRow,
    ]

    /** Maps whole row to an option. Useful for outer joins. */
    def ? = (
      (
        Rep.Some(id),
        Rep.Some(blockId),
        houseId,
        Rep.Some(month),
        Rep.Some(year),
        Rep.Some(costPerMl),
        Rep.Some(updatedAt),
        Rep.Some(createdAt),
      ),
    ).shaped.<>(
      { r =>
        import r._;
        _1.map(_ =>
          (WaterReadingsSettingsRow.apply _).tupled((
            _1.get,
            _2.get,
            _3,
            _4.get,
            _5.get,
            _6.get,
            _7.get,
            _8.get,
          )),
        )
      },
      (_: Any) => throw new Exception("Inserting into ? projection not supported."),
    )

    /** Database column id SqlType(uuid) */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id")

    /** Database column block_id SqlType(uuid) */
    val blockId: Rep[java.util.UUID] = column[java.util.UUID]("block_id")

    /** Database column house_id SqlType(uuid), Default(None) */
    val houseId: Rep[Option[java.util.UUID]] =
      column[Option[java.util.UUID]]("house_id", O.Default(None))

    /** Database column month SqlType(int4) */
    val month: Rep[Int] = column[Int]("month")

    /** Database column year SqlType(int4) */
    val year: Rep[Int] = column[Int]("year")

    /** Database column cost_per_ml SqlType(numeric) */
    val costPerMl: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("cost_per_ml")

    /** Database column updated_at SqlType(timestamp) */
    val updatedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_at")

    /** Database column created_at SqlType(timestamp) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Primary key of WaterReadingsSettings (database name pk_water_readings_settings) */
    val pk = primaryKey("pk_water_readings_settings", (id, blockId, month, year))

    /** Foreign key referencing Blocks (database name water_readings_settings_block_id_fkey) */
    lazy val blocksFk = foreignKey("water_readings_settings_block_id_fkey", blockId, Blocks)(
      r => r.id,
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )

    /** Foreign key referencing House (database name water_readings_settings_house_id_fkey) */
    lazy val houseFk = foreignKey("water_readings_settings_house_id_fkey", houseId, House)(
      r => Rep.Some(r.id),
      onUpdate = ForeignKeyAction.NoAction,
      onDelete = ForeignKeyAction.NoAction,
    )
  }

  /** Collection-like TableQuery object for table WaterReadingsSettings */
  lazy val WaterReadingsSettings = new TableQuery(tag => new WaterReadingsSettings(tag))
}
