package com.lavage.app.service;

import com.lavage.app.models.Booking;
import com.lavage.app.models.CarWash;
import com.lavage.app.models.Shift;
import com.lavage.app.models.WashType;
import com.lavage.app.repository.BookingRepository;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.ShiftRepository;
import com.lavage.app.repository.WashTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AvailabilityService {

    @Autowired
    private CarWashRepository carWashRepository;

    @Autowired
    private WashTypeRepository washTypeRepository;

    @Autowired
    private ShiftRepository shiftRepository;

    @Autowired
    private BookingRepository bookingRepository;

    // Intervalle de proposition (ex: toutes les 15 minutes pour plus de flexibilité)
    private static final int SLOT_INTERVAL_MINUTES = 15;

    /**
     * Calcule tous les créneaux disponibles pour une combinaison donnée.
     * Prend en compte la capacité de l'effectif actuel (Shift capacity) et les réservations existantes.
     */
    public List<LocalTime> getAvailableSlots(Long carWashId, LocalDate date, Long washTypeId) {
        // 1. Récupérer les données de base
        CarWash carWash = carWashRepository.findById(carWashId)
                .orElseThrow(() -> new RuntimeException("Station de lavage non trouvée"));

        WashType washType = washTypeRepository.findById(washTypeId)
                .orElseThrow(() -> new RuntimeException("Type de lavage non trouvé"));

        List<Shift> shifts = shiftRepository.findByCarWashId(carWashId);
        if (shifts.isEmpty()) {
            LocalTime open = carWash.getOpeningTime() != null ? carWash.getOpeningTime() : LocalTime.of(8, 0);
            LocalTime close = carWash.getClosingTime() != null ? carWash.getClosingTime() : LocalTime.of(20, 0);
            Integer cap = carWash.getSimultaneousCapacity() != null ? carWash.getSimultaneousCapacity() : 1;
            
            Shift dummyShift = new Shift();
            dummyShift.setStartTime(open);
            dummyShift.setEndTime(close);
            dummyShift.setCapacity(cap);
            dummyShift.setName("Standard Shift");
            shifts = List.of(dummyShift);
        }
        
        // Exclure les réservations annulées
        List<Booking> existingBookings = bookingRepository.findByCarWashIdAndBookingDateAndStatusNot(carWashId, date, "CANCELLED");

        List<LocalTime> availableSlots = new ArrayList<>();
        int duration = washType.getEstimatedDuration();

        // 2. Analyser chaque équipe (Shift) de la station
        for (Shift shift : shifts) {
            LocalTime currentSlotStart = shift.getStartTime();
            int capacity = Math.min(
                carWash.getSimultaneousCapacity() != null ? carWash.getSimultaneousCapacity() : 999,
                (shift.getCapacity() != null && shift.getCapacity() > 0) ? shift.getCapacity() : 1
            );

            // Avancer créneau par créneau jusqu'à ce qu'un lavage ne puisse pas finir avant la fin du shift
            while (!currentSlotStart.plusMinutes(duration).isAfter(shift.getEndTime())) {
                LocalTime potentialSlotEnd = currentSlotStart.plusMinutes(duration);

                // Compter le nombre de réservations concourantes (chevauchement)
                long overlappingCount = 0;
                for (Booking booking : existingBookings) {
                    boolean overlaps = currentSlotStart.isBefore(booking.getEndTime()) && potentialSlotEnd.isAfter(booking.getStartTime());
                    if (overlaps) {
                        overlappingCount++;
                    }
                }

                // S'il reste de l'effectif, le créneau est libre
                if (overlappingCount < capacity) {
                    availableSlots.add(currentSlotStart);
                }

                // Avancer le pointeur de temps
                currentSlotStart = currentSlotStart.plusMinutes(SLOT_INTERVAL_MINUTES);
                
                // Prévention de la boucle infinie si on traverse minuit (00:00)
                if (currentSlotStart.isBefore(shift.getStartTime())) {
                    break;
                }
            }
        }

        // 3. Éliminer les doublons, filtrer les horaires passés, et trier
        LocalTime now = LocalTime.now();
        boolean isToday = date.equals(LocalDate.now());

        return availableSlots.stream()
            .distinct()
            .filter(slot -> {
                // Si c'est aujourd'hui, filtrer les horaires passés
                if (isToday) {
                    return slot.isAfter(now.plusMinutes(30)); // Au moins 30min dans le futur
                }
                return true; // Pour les dates futures, garder tous les horaires
            })
            .sorted()
            .toList();
    }
}
