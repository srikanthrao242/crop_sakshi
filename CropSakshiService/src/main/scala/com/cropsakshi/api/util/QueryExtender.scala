package com.cropsakshi.api.util

import com.cropsakshi.api.data.request.{ SortField, SortRequest }
import slick.ast.Ordering
import slick.lifted.{ ColumnOrdered, Ordered, Query, Rep }

/** Dynamic sort for generated view tables (water_measure's QueryExtender). Views get `sortColumns` from codegen. */
object QueryExtender {

  trait HasSortColumns {
    val sortColumns: Map[String, Rep[?]]
  }

  extension [E <: HasSortColumns, U, C[_]](query: Query[E, U, C])
    def dynamicSortBy(sort: Option[SortRequest]): Query[E, U, C] =
      sort.map(_.sorts).getOrElse(Nil).foldRight(query) { case (SortField(field, direction), q) =>
        val dir = if (direction.equalsIgnoreCase("desc")) Ordering.Desc else Ordering.Asc
        q.sortBy(e => e.sortColumns.get(field).map(c => ColumnOrdered(c, Ordering(dir)): Ordered).getOrElse(new Ordered(Vector.empty)))
      }
}
