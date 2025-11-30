package utils;

import dao.ReservationDao;
import dao.ReservationServiceDao;
import dao.RoomDao;
import models.Reservation;
import models.Room;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BillingUtil {

    public static class Breakdown {
        public final long nights;
        public final double roomRate;
        public final double roomSubtotal;
        public final double servicesTotal;
        public final double grandTotal;

        public Breakdown(long nights, double roomRate, double roomSubtotal,
                         double servicesTotal, double grandTotal) {
            this.nights = nights;
            this.roomRate = roomRate;
            this.roomSubtotal = roomSubtotal;
            this.servicesTotal = servicesTotal;
            this.grandTotal = grandTotal;
        }

        @Override
        public String toString() {
            return String.format(
                "Nights: %d × Rate: %.2f = Room: %.2f | Services: %.2f | Total: %.2f",
                nights, roomRate, roomSubtotal, servicesTotal, grandTotal
            );
        }
    }

    public static Breakdown computeTotal(int reservationId,
                                         ReservationDao reservationDao,
                                         RoomDao roomDao,
                                         ReservationServiceDao rsDao) {

        Reservation res = reservationDao.findById(reservationId);
        if (res == null) return null;

        Room room = roomDao.findById(res.getRoomId());
        if (room == null) return null;

        LocalDate in = LocalDate.parse(res.getCheckInDate());   // YYYY-MM-DD
        LocalDate out = LocalDate.parse(res.getCheckOutDate());
        long nights = ChronoUnit.DAYS.between(in, out);
        if (nights <= 0) nights = 1; // safety: minimum 1 night

        double roomRate = room.getPricePerNight();
        double roomSubtotal = nights * roomRate;
        double servicesTotal = rsDao.totalForReservation(reservationId);
        double grandTotal = roomSubtotal + servicesTotal;

        return new Breakdown(nights, roomRate, roomSubtotal, servicesTotal, grandTotal);
    }
}
