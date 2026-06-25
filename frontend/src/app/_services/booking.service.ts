import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

export interface Availability {
  id?: number;
  startTime: string;
  endTime: string;
  available: boolean;
}

export interface BookingRequest {
  carWashId: number;
  washTypeId: number;
  vehicleId: number;
  startTime: string;
}

@Injectable({
  providedIn: 'root'
})
export class BookingService {
  private API_URL = 'http://localhost:8080/api/bookings';

  constructor(private http: HttpClient) { }

  getAvailability(carWashId: number, date: string, washTypeId: number): Observable<Availability[]> {
    return this.http.get<string[]>(`${this.API_URL}/available-slots?carWashId=${carWashId}&date=${date}&washTypeId=${washTypeId}`)
      .pipe(
        map((slots: string[]) => {
          return slots.map(slot => {
            const timeStr = slot.length === 5 ? `${slot}:00` : slot;
            return {
              startTime: `${date}T${timeStr}`,
              endTime: '',
              available: true
            };
          });
        })
      );
  }

  createBooking(request: BookingRequest): Observable<any> {
    const parts = request.startTime.split('T');
    const bookingDate = parts[0];
    const startTime = parts[1].substring(0, 5);

    const body = {
      carWashId: request.carWashId,
      washTypeId: request.washTypeId,
      vehicleId: request.vehicleId,
      bookingDate: bookingDate,
      startTime: startTime
    };

    return this.http.post(this.API_URL, body);
  }

  getUserVehicles(): Observable<any[]> {
    return this.http.get<any[]>(`http://localhost:8080/api/users/vehicles`);
  }

  getUserBookings(): Observable<any[]> {
    return this.http.get<any[]>(`${this.API_URL}/my-bookings`);
  }

  cancelBooking(bookingId: number): Observable<any> {
    return this.http.put(`${this.API_URL}/${bookingId}/status`, { status: 'CANCELLED' });
  }
}
