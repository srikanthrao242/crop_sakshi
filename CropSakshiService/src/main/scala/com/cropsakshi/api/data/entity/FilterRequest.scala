package com.cropsakshi.api.data.entity

import io.circe.generic.JsonCodec
import slick.jdbc.{ PositionedParameters, SQLActionBuilder, SetParameter }
import slick.lifted.CanBeQueryCondition

@JsonCodec case class FilterField(field: String, operator: String, value: String)
@JsonCodec case class SortField(field: String, dir: String)
@JsonCodec case class SortRequest(sorts: Seq[SortField])
@JsonCodec case class FilterRequest(filters: Seq[FilterField])
