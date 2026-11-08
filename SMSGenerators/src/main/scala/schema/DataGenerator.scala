package schema

import java.util.UUID
import java.util.UUID.randomUUID

object DataGenerator extends App {

  val code            = "PERMISSIONS"
  val displayName     = "permissions"
  val descriptionView = "permissions"

  val list            = List("WM_VIEW_", "WM_EDIT_")
  val displayList     = List("User View", "User View")
  val descriptionList = List("User View", "User View")

  val permissionTypeId  = UUID.fromString("3f63e24d-751a-4630-903d-2b6fad4ef21e")
  val permissionGroupId = UUID.fromString("41af2599-c974-4288-9743-62df7c90f52c")

  println(list.zipWithIndex.map {
    case (v, i) =>
      val display                     = displayList(i).concat(" ").concat(displayName)
      val description                 = descriptionList(i).concat(" ").concat(descriptionView)
      val uuid                        = randomUUID()
      val permissionInsertString      =
        s"""INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active, inactivate_date, additional_fields, has_external_table, external_table, is_parent, uri, parent_dictionary_id) VALUES ('$uuid', '${v.concat(
            code,
          )}', '$description', '$display', '$permissionTypeId', 'True', NULL, NULL, NULL, NULL, 'False', NULL, NULL);"""
      val permissionGroupInsertString =
        s"""INSERT INTO permission_group_has_permission (dict_permission_group_id, dict_permission_id, start_date, end_date) VALUES ('$permissionGroupId', '$uuid', '2023-03-29 00:00:00', NULL);"""
      s"""$permissionInsertString
         |
         |$permissionGroupInsertString
         |
         |""".stripMargin
  }.mkString("\n"))

}
