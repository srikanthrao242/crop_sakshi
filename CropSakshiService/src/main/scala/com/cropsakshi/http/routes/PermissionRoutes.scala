package com.cropsakshi.http.routes

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.request.{ Empty, SimpleRequest }
import com.cropsakshi.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.cropsakshi.api.data.request.PaginatedRequest
import com.cropsakshi.api.services.repository.{ AuditRepository, PermissionRepository }
import com.cropsakshi.api.util.Permissions.*
import io.circe.generic.auto.*
import sttp.tapir.generic.auto.*
import sttp.tapir.json.circe.*
import zio.*

import java.util.UUID

object PermissionRoutes {
  private val Tag  = "Permissions"
  private def repo = ZIO.service[PermissionRepository]

  val routes = List(
    Secure.post[SimpleRequest[Empty], SimpleResponse[List[PermissionGroup]]]("permission/groups", Tag, CS_VIEW_PERMISSIONS, CS_VIEW_USER)(
      (_, _) => repo.flatMap(_.groups()).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[Empty], SimpleResponse[List[PermissionInfo]]]("permission/all", Tag, CS_VIEW_PERMISSIONS)(
      (_, _) => repo.flatMap(_.permissions()).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[UUID], SimpleResponse[List[PermissionInfo]]]("permission/group/permissions", Tag, CS_VIEW_PERMISSIONS)(
      (_, req) => repo.flatMap(_.groupPermissions(req.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[GroupPermissionChange], SimpleResponse[Boolean]]("permission/group/assign", Tag, CS_EDIT_PERMISSIONS)(
      (s, req) => repo.flatMap(_.assign(req.payload, s)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[GroupPermissionChange], SimpleResponse[Boolean]]("permission/group/remove", Tag, CS_EDIT_PERMISSIONS)(
      (s, req) => repo.flatMap(_.remove(req.payload, s)).map(SimpleResponse(_)),
    ),
    Secure.post[PaginatedRequest[AuditFilter], PaginatedResponse[AuditEntry]]("audit/list", "Audit", CS_VIEW_AUDIT)(
      (_, req) =>
        ZIO.serviceWithZIO[AuditRepository](_.list(req.payload.entity, req.payload.entityId, req.limit, req.offset))
          .map((items, total) => PaginatedResponse(items, total, req.offset, req.limit)),
    ),
  )
}
