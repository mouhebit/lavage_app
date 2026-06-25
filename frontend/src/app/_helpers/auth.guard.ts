import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot, Router } from '@angular/router';
import { TokenStorageService } from '../_services/token-storage.service';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {

  constructor(private tokenStorage: TokenStorageService, private router: Router) { }

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean {
    const user = this.tokenStorage.getUser();
    
    // Si connecté
    if (user && Object.keys(user).length !== 0) {
      
      // Vérification des rôles si définis dans les routes
      if (route.data['roles']) {
        const userRoles = user.roles || [];
        const allowedRoles = route.data['roles'];
        
        const hasRole = userRoles.some((role: string) => allowedRoles.includes(role));
        
        if (!hasRole) {
          this.router.navigate(['/']); // redirection accès non autorisé
          return false;
        }
      }
      return true;
    }

    // Non connecté, rediriger vers login
    this.router.navigate(['/login'], { queryParams: { returnUrl: state.url } });
    return false;
  }
}
