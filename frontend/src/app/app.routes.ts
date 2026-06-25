import { Routes } from '@angular/router';
import { AuthGuard } from './_helpers/auth.guard';
import { LoginComponent } from './login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { ForgotPasswordComponent } from './auth/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './auth/reset-password/reset-password.component';
import { ShopComponent } from './shop/shop.component';
import { CheckoutComponent } from './checkout/checkout.component';
import { OrderHistoryComponent } from './order-history/order-history.component';
import { LoyaltyDashboardComponent } from './loyalty/loyalty-dashboard.component';
import { AdminDashboardComponent } from './admin-dashboard/admin-dashboard.component';
import { QueueManagementComponent } from './queue-management/queue-management.component';
import { FinanceDashboardComponent } from './finance-dashboard/finance-dashboard.component';
import { AdminProductComponent } from './admin-product/admin-product.component';
import { MapComponent } from './map/map.component';
import { UserHomeComponent } from './home/user-home.component';
import { BookingFormComponent } from './booking-form/booking-form.component';
import { TrackingComponent } from './tracking/tracking.component';
import { SuperAdminDashboardComponent } from './super-admin/super-admin-dashboard.component';
import { LandingComponent } from './landing/landing.component';
import { PartnerComponent } from './partner/partner.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'forgot-password', component: ForgotPasswordComponent },
  { path: 'reset-password', component: ResetPasswordComponent },
  { path: 'shop', component: ShopComponent },
  { path: 'home', component: UserHomeComponent, canActivate: [AuthGuard] },
  { path: 'checkout', component: CheckoutComponent, canActivate: [AuthGuard] },
  { path: 'order-history', component: OrderHistoryComponent, canActivate: [AuthGuard] },
  { path: 'loyalty', component: LoyaltyDashboardComponent, canActivate: [AuthGuard] },
  { path: 'map', component: MapComponent },
  { path: 'carwash/:id/book', component: BookingFormComponent },
  { path: 'profile', loadComponent: () => import('./profile/profile.component').then(m => m.ProfileComponent), canActivate: [AuthGuard] },
  { path: 'tracking/:id', component: TrackingComponent },
  { path: 'admin', component: AdminDashboardComponent, canActivate: [AuthGuard], data: { roles: ['ROLE_ADMIN_LAVAGE', 'ROLE_SUPER_ADMIN'] } },
  { path: 'admin/queue', component: QueueManagementComponent, canActivate: [AuthGuard], data: { roles: ['ROLE_ADMIN_LAVAGE', 'ROLE_SUPER_ADMIN'] } },
  { path: 'admin/finance', component: FinanceDashboardComponent, canActivate: [AuthGuard], data: { roles: ['ROLE_ADMIN_LAVAGE', 'ROLE_SUPER_ADMIN'] } },
  { path: 'admin/products', component: AdminProductComponent, canActivate: [AuthGuard], data: { roles: ['ROLE_ADMIN_LAVAGE', 'ROLE_SUPER_ADMIN'] } },
  { path: 'superadmin', component: SuperAdminDashboardComponent, canActivate: [AuthGuard], data: { roles: ['ROLE_SUPER_ADMIN'] } },
  { path: 'partenaires', component: PartnerComponent },
  { path: '', component: LandingComponent }
];
