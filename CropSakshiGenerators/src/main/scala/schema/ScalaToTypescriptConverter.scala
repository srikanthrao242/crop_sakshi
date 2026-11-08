package schema

import com.cropsakshi.api.data.entity.{ AddContactAddressReq, AddContactEmailReq, AddContactPhoneReq, AddExpensesReq, AddHouseReq, AddSocietyBankDetailsReq, AddSubscriptionReq, AddWaterReadingsReq, AssignPermissionToPermissionGroup, AssignUserTaskReq, BalanceResponse, Bills, Blocks, ChatMessages, ContactEmailData, ContactPhoneData, ContactsAddressData, CreateUserRequestByAdmin, DeleteContactAddressReq, DeleteContactEmailReq, DeleteContactPhoneReq, FetchMessagesInGroup, FilterSubscription, GetFilterWaterReadingsReq, House, HouseMaintenanceSettings, HouseSales, HouseTenants, PermissionGroup, RemovePermissionFromPermissionGroup, SMSSession, SendMessage, SocietyData, Subscriptions, Transaction, UpdateContactAddressReq, UpdateContactEmailReq, UpdateContactPhoneReq, UpdateExpensesReq, UpdateHouseRentalRequest, UpdateHouseReq, UpdateSocietyBankDetailsReq, UpdateSocietyData, UpdateSubscriptionsReq, UpdateUserRequest, UpdateUserTaskAssignmentReq, UpdateWaterReadingsReq, User, UserBalanceReq, UserLoginReq, UserPermissionInfo, VUserTask, WaterReadingSettings, WaterReadings }
import zio.stream.ZStream

import scala.util._

object ScalaToTypescriptConverter {

  val booleanFields = List("locked", "active", "isActive", "isPrimary")

  def generateTypeScriptInterfaces(): ZStream[Any, Nothing, String] = {
    // Convert Scala case classes to TypeScript interfaces

    val interfaceStrings = Seq(
      getAllUserDefinedClasses[SMSSession],
      getAllUserDefinedClasses[User],
      getAllUserDefinedClasses[CreateUserRequestByAdmin],
      getAllUserDefinedClasses[UserPermissionInfo],
      getAllUserDefinedClasses[SocietyData],
      getAllUserDefinedClasses[AddContactEmailReq],
      getAllUserDefinedClasses[UpdateContactEmailReq],
      getAllUserDefinedClasses[DeleteContactEmailReq],
      getAllUserDefinedClasses[AddContactPhoneReq],
      getAllUserDefinedClasses[UpdateContactPhoneReq],
      getAllUserDefinedClasses[DeleteContactPhoneReq],
      getAllUserDefinedClasses[AddContactAddressReq],
      getAllUserDefinedClasses[UpdateContactAddressReq],
      getAllUserDefinedClasses[DeleteContactAddressReq],
      getAllUserDefinedClasses[ContactsAddressData],
      getAllUserDefinedClasses[ContactEmailData],
      getAllUserDefinedClasses[ContactPhoneData],
      getAllUserDefinedClasses[UpdateSocietyData],
      getAllUserDefinedClasses[Blocks],
      getAllUserDefinedClasses[House],
      getAllUserDefinedClasses[AddHouseReq],
      getAllUserDefinedClasses[UpdateHouseReq],
      getAllUserDefinedClasses[UserLoginReq],
      getAllUserDefinedClasses[UpdateUserRequest],
      getAllUserDefinedClasses[AddExpensesReq],
      getAllUserDefinedClasses[UpdateExpensesReq],
      getAllUserDefinedClasses[FilterSubscription],
      getAllUserDefinedClasses[AddSubscriptionReq],
      getAllUserDefinedClasses[UpdateSubscriptionsReq],
      getAllUserDefinedClasses[Subscriptions],
      getAllUserDefinedClasses[GetFilterWaterReadingsReq],
      getAllUserDefinedClasses[AddWaterReadingsReq],
      getAllUserDefinedClasses[UpdateWaterReadingsReq],
      getAllUserDefinedClasses[WaterReadings],
      getAllUserDefinedClasses[WaterReadingSettings],
      getAllUserDefinedClasses[UserBalanceReq],
      getAllUserDefinedClasses[BalanceResponse],
      getAllUserDefinedClasses[PermissionGroup],
      getAllUserDefinedClasses[AssignPermissionToPermissionGroup],
      getAllUserDefinedClasses[RemovePermissionFromPermissionGroup],
      getAllUserDefinedClasses[ChatMessages],
      getAllUserDefinedClasses[SendMessage],
      getAllUserDefinedClasses[FetchMessagesInGroup],
      getAllUserDefinedClasses[Transaction],
      getAllUserDefinedClasses[AssignUserTaskReq],
      getAllUserDefinedClasses[UpdateUserTaskAssignmentReq],
      getAllUserDefinedClasses[VUserTask],
      getAllUserDefinedClasses[AddSocietyBankDetailsReq],
      getAllUserDefinedClasses[UpdateSocietyBankDetailsReq],
      getAllUserDefinedClasses[HouseMaintenanceSettings],
      getAllUserDefinedClasses[Bills],
      getAllUserDefinedClasses[HouseTenants],
      getAllUserDefinedClasses[UpdateHouseRentalRequest],
      getAllUserDefinedClasses[HouseSales],
    ).flatten.distinctBy(_.getSimpleName).map(cls => generateInterface(cls)()).toList

    ZStream.fromIterable(interfaceStrings)
  }

  def getAllUserDefinedClasses(cls: Class[_], visited: Set[Class[_]] = Set.empty): Set[Class[_]] = {
    if (isUserDefinedType(cls.getTypeName) && isTrait(cls)) {
      val updatedVisited = visited + cls
      getSealedTraitSubclasses(cls).flatMap { f =>
        getAllUserDefinedClasses(f, (f :: updatedVisited.toList).toSet)
      }.toSet
    } else if (isUserDefinedType(cls.getTypeName)) {
      val updatedVisited = visited + cls
      cls.getDeclaredFields.flatMap(field => {
        extractStringBetweenAnchor(field.getGenericType.getTypeName).toList.flatMap(
          _.split(","),
        ) match {
          case l :: Nil      =>
            getAllUserDefinedClasses(Class.forName(l), updatedVisited)
          case l :: r :: Nil =>
            getAllUserDefinedClasses(Class.forName(l), updatedVisited) ++ getAllUserDefinedClasses(
              Class.forName(r),
              updatedVisited,
            )
          case _             => getAllUserDefinedClasses(field.getType, updatedVisited)
        }
      }).toSet
    } else {
      visited
    }

  }

  def getAllUserDefinedClasses[T]()(implicit tag: reflect.ClassTag[T]): Set[Class[_]] =
    getAllUserDefinedClasses(tag.runtimeClass, Set.empty)

  def generateInterface(clazz: Class[_]): () => String = () => {
    val className = clazz.getSimpleName

    // Extract fields from case class T and handle nested types recursively
    val fields = scala.util.Try {
      val fields = clazz.getDeclaredFields.map { field =>
        val fieldName             = field.getName
        val (fieldType, isOption) =
          mapScalaToTypescriptType(fieldName, field.getGenericType.getTypeName)

        if (isOption) {
          s"  $fieldName?: $fieldType;"
        } else {
          s"  $fieldName: $fieldType;"
        }
      }
      fields.mkString("\n")
    } match {
      case Success(fields)    => fields
      case Failure(exception) =>
        exception.printStackTrace()
        println(s"Error generating TypeScript interface for $className: ${exception.getMessage}")
        ""
    }

    if (isUserDefinedType(clazz.getTypeName) && isTrait(clazz)) {
      val subclasses = getSealedTraitSubclasses(clazz)
      val unionType  = subclasses.map(_.getSimpleName).map(name => s"I$name").mkString(" | ")
      s"\nexport type I$className = $unionType;\n"
    } else s"export interface I$className {\n$fields\n}\n"

  }

  def extractStringBetweenAnchor(input: String): Option[String] = {
    val pattern = "<(.*?)>".r
    val result  = pattern.findFirstMatchIn(input)
    result.map(_.group(1))
  }

  def mapScalaToTypescriptType(
    fieldName: String,
    scalaType: String,
    isOption: Boolean = false,
  ): (String, Boolean) = {
    val premitiveScalaType = scalaType.replaceFirst("java.lang.", "").replaceFirst(
      "java.util.",
      "",
    ).replaceFirst("java.sql", "").replaceFirst("java.time.", "").replaceFirst("scala.math.", "")
    // Check if the scalaType is user-defined or a known Scala type
    if (isUserDefinedType(scalaType) && isTrait(Class.forName(scalaType))) {
      val clazz = Class.forName(scalaType).getSimpleName
      (s"I$clazz", isOption)
    } else if (isUserDefinedType(scalaType)) {
      // Handle user-defined type
      val clazz = Class.forName(scalaType).getSimpleName
      (s"I$clazz", isOption)
    } else {
      val intList     = List("int", "Integer", "Int")
      val doubleList  = List("double", "Double", "float", "Float", "BigDecimal", "Long", "long")
      val stringList  = List("String", "string", "UUID")
      val booleanList = List("Boolean", "boolean")
      val dateList    = List("LocalDate", "Date")
      val objectList  = List("Object")
      val allList     =
        intList ::: doubleList ::: stringList ::: booleanList ::: dateList ::: objectList
      // Handle known Scala types and collections
      premitiveScalaType match {
        case "int" | "Integer" | "Int"                                                => ("number", isOption)
        case "double" | "Double" | "float" | "Float" | "BigDecimal" | "Long" | "long" =>
          ("number", isOption)
        case "String" | "UUID"                                                        => ("string", isOption)
        case "Boolean" | "boolean"                                                    => ("boolean", isOption)
        case "Object" | "object" if booleanFields.contains(fieldName)                 => ("boolean", isOption)
        case "Object" if fieldName.contains("number") || fieldName.contains("Number") =>
          ("number", isOption)
        case "LocalDate" | "LocalDate" | "LocalDateTime"                              => ("Date", isOption)
        case t
            if t.startsWith("scala.collection.immutable") && !t.startsWith(
              "scala.collection.immutable.Map",
            ) && !t.startsWith("scala.collection.immutable.HashMap") =>
          extractStringBetweenAnchor(t) match {
            case Some(l) =>
              val (fieldType, isOpt) = mapScalaToTypescriptType(fieldName, l, isOption)
              (s"$fieldType[]", isOpt)
            case None    =>
              ("any[]", isOption)
          }
        case _                                                                        =>
          extractStringBetweenAnchor(premitiveScalaType).toList.flatMap(_.split(",")) match {
            case l :: Nil if scalaType.startsWith("scala.Option") =>
              val (fieldType, isOption) = mapScalaToTypescriptType(fieldName, l, isOption = true)
              (s"$fieldType", isOption)
            case keyType :: valueType :: Nil                      =>
              val (fieldTypeK, _)         = mapScalaToTypescriptType(fieldName, keyType.trim)
              val (fieldTypeV, isOptionV) = mapScalaToTypescriptType(fieldName, valueType.trim)
              (s"{ [key: $fieldTypeK]: $fieldTypeV; }", isOptionV)
            case _                                                => ("any", isOption)
          }
      }
    }
  }

  // Example method to check if a Scala type is user-defined
  def isUserDefinedType(scalaType: String): Boolean =
    // Example check: assuming user-defined types are in a specific package
    scalaType.startsWith("schema") || scalaType.startsWith("com.cropsakshi.api.data.entity")

  def isTrait(clazz: Class[_]): Boolean = {
    val mirror = scala.reflect.runtime.universe.runtimeMirror(clazz.getClassLoader)
    val symbol = mirror.classSymbol(clazz)
    symbol.isSealed || symbol.isTrait
  }

  def getSealedTraitSubclasses(clazz: Class[_]): Seq[Class[_]] = {
    val mirror     = scala.reflect.runtime.universe.runtimeMirror(clazz.getClassLoader)
    val symbol     = mirror.classSymbol(clazz)
    val subclasses = symbol.knownDirectSubclasses
    subclasses.map(sub => Class.forName(sub.asClass.fullName)).toSeq
  }
}
