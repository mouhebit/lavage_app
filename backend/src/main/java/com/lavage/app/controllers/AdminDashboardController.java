package com.lavage.app.controllers;

import com.lavage.app.models.CarWash;
import com.lavage.app.payload.response.MessageResponse;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.services.DashboardService;
import com.lavage.app.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    @Autowired private DashboardService dashboardService;
    @Autowired private CarWashRepository carWashRepository;

    private boolean canAccessCarWash(Long carWashId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"))) return true;
        if (!(auth.getPrincipal() instanceof UserDetailsImpl)) return false;
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Optional<CarWash> cw = carWashRepository.findById(carWashId);
        return cw.isPresent() && cw.get().getAdmin() != null && cw.get().getAdmin().getId().equals(userDetails.getId());
    }

    private Long getAdminId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getPrincipal() instanceof UserDetailsImpl) return ((UserDetailsImpl) auth.getPrincipal()).getId();
        return null;
    }

    @GetMapping("/my-carwashes")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> getMyCarWashes() {
        Long adminId = getAdminId();
        if (adminId == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.ok(dashboardService.getMyCarWashes(adminId));
    }

    @GetMapping("/today")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> getTodayKpis(@RequestParam Long carWashId) {
        if (!canAccessCarWash(carWashId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Accès refusé."));
        return ResponseEntity.ok(dashboardService.getTodayKpis(carWashId));
    }

    @GetMapping("/evolution")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> getRevenueEvolution(@RequestParam Long carWashId) {
        if (!canAccessCarWash(carWashId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Accès refusé."));
        return ResponseEntity.ok(dashboardService.getRevenueEvolution(carWashId));
    }

    @GetMapping("/repartition")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> getRepartition(@RequestParam Long carWashId) {
        if (!canAccessCarWash(carWashId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Accès refusé."));
        return ResponseEntity.ok(dashboardService.getRepartition(carWashId));
    }

    @GetMapping("/peak-hours")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> getPeakHours(@RequestParam Long carWashId) {
        if (!canAccessCarWash(carWashId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Accès refusé."));
        return ResponseEntity.ok(dashboardService.getPeakHours(carWashId));
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> getSessions(
            @RequestParam Long carWashId,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo,
            @RequestParam(required = false) Integer hourFrom,
            @RequestParam(required = false) Integer hourTo) {
        if (!canAccessCarWash(carWashId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse("Accès refusé."));
        return ResponseEntity.ok(dashboardService.getSessions(carWashId, date, dateFrom, dateTo, hourFrom, hourTo));
    }
}
