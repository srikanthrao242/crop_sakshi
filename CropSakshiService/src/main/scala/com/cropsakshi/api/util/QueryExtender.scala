package com.cropsakshi.api.util

import com.cropsakshi.api.data.entity.{ SortField, SortRequest }
import slick.ast.Ordering
import slick.lifted.{ CanBeQueryCondition, ColumnOrdered, Ordered, Query, Rep }

import scala.util.control.NoStackTrace

// Based off https://stackoverflow.com/questions/42383842/dynamic-order-by-in-scala-slick-with-several-columns
object QueryExtender {

  case class InvalidSort(invalidField: String) extends Exception with NoStackTrace

  case class InvalidFilter(invalidField: String) extends Exception with NoStackTrace

  trait HasSortColumns {
    val sortColumns: Map[String, Rep[_]]
  }

  implicit class QueryExtender[E <: HasSortColumns, U, C[_]](query: Query[E, U, C]) {

    case class MaybeFilter[X, Y, C[_]](val query: slick.lifted.Query[X, Y, C]) {

      def filter[T, R: CanBeQueryCondition](data: Option[T])(f: T => X => R) =
        data.map(v =>
          MaybeFilter(query.withFilter(f(v))),
        ).getOrElse(this)
    }

    /** Sorts the query by multiple columns in order. Invalid sort names are skipped */
    def dynamicSortBy(sortBy: Option[SortRequest]): Query[E, U, C] = {

      if (sortBy.isDefined) {

        sortBy.get.sorts.foldRight(query) {
          case (SortField(field, direction), queryToSort) =>
            val sortDirection                   = direction match {
              case "asc"  => Ordering.Asc
              case "desc" => Ordering.Desc
              case _      => Ordering.Asc
            }
            val sortOrderRep: Rep[_] => Ordered =
              ColumnOrdered(_, Ordering(sortDirection))
            val sortColumnRep: E => Rep[_]      =
              _.sortColumns.getOrElse(field, throw InvalidSort(field))
            queryToSort.sortBy(sortColumnRep)(sortOrderRep)

        }
      } else {
        query
      }
    }
  }
}
