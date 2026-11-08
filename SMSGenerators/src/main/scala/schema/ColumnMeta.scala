package schema

case class ColumnMeta(
  tableName: String,
  columnName: String,
  dataType: String,
  isNullable: Boolean,
  isAutoIncrement: String,
  schema: String,
  dataTypeInt: Int,
  displayName: Option[String] = None,
)
