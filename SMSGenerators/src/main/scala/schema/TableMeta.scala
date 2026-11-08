package schema

case class TableMeta(
  tableName: String,
  columns: List[ColumnMeta],
  formSchemaExcludeDisplayColumns: List[String] = List.empty,
  formTitle: Option[String] = None,
)
