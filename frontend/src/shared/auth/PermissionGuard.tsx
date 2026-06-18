import { ReactNode } from "react";
import { hasAnyRole, RoleCode } from "../api/client";
import { ForbiddenState } from "../components/AsyncStates";

export function PermissionGuard({ roles, children }: { roles: RoleCode[]; children: ReactNode }) {
  if (!hasAnyRole(roles)) {
    return <ForbiddenState />;
  }
  return <>{children}</>;
}
