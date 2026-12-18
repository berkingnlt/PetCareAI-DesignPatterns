package com.example.demo.patterns;

import com.example.demo.model.Appointment;
import com.example.demo.model.Availability;
import com.example.demo.patterns.command.*;
import com.example.demo.patterns.facade.AppointmentFacade;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.AvailabilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AppointmentCommandTest {
    private AppointmentFacade facade;
    private AppointmentCommandInvoker invoker;
    private Appointment booking;
    private Availability slot;

    @BeforeEach void setUp() {
        AppointmentRepository appointments = mock(AppointmentRepository.class);
        AvailabilityRepository slots = mock(AvailabilityRepository.class);
        facade = new AppointmentFacade(appointments, slots);
        invoker = new AppointmentCommandInvoker();

        booking = new Appointment();
        booking.setId(1L); booking.setStatus("pending"); booking.setAvailId(6L);
        slot = new Availability(); slot.setId(6L); slot.setIsBooked(true);

        when(appointments.findById(1L)).thenReturn(Optional.of(booking));
        when(appointments.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(slots.findForUpdate(6L)).thenReturn(Optional.of(slot));
    }

    @Test void quoteCanBeUndoneBackToPending() {
        invoker.run(new QuoteAppointmentCommand(facade, 1L, 250));
        assertEquals("quoted", booking.getStatus());
        assertEquals(250.0, booking.getPrice());

        invoker.undoLast(1L, booking.getStatus());
        assertEquals("pending", booking.getStatus());
        assertNull(booking.getPrice());
        assertEquals(2, invoker.history(1L).size());
        assertFalse(invoker.canUndo(1L));
    }

    @Test void customerConfirmationCannotBeUndone() {
        invoker.run(new QuoteAppointmentCommand(facade, 1L, 300));
        invoker.run(new ConfirmAppointmentCommand(facade, 1L));
        assertEquals("confirmed", booking.getStatus());
        assertThrows(IllegalStateException.class, () -> invoker.undoLast(1L, "confirmed"));
        assertEquals("confirmed", booking.getStatus());
    }

    @Test void undoingRejectionRestoresStatusAndReservesSlotAgain() {
        invoker.run(new QuoteAppointmentCommand(facade, 1L, 400));
        invoker.run(new RejectAppointmentCommand(facade, 1L));
        assertEquals("rejected", booking.getStatus());
        assertFalse(slot.getIsBooked());

        invoker.undoLast(1L, booking.getStatus());
        assertEquals("quoted", booking.getStatus());
        assertEquals(400.0, booking.getPrice());
        assertTrue(slot.getIsBooked());
    }

    @Test void rejectionUndoFailsWhenSlotWasTakenMeanwhile() {
        invoker.run(new RejectAppointmentCommand(facade, 1L));
        slot.setIsBooked(true); // saat baska bir musteriye verildi
        assertThrows(IllegalStateException.class, () -> invoker.undoLast(1L, booking.getStatus()));
        assertEquals("rejected", booking.getStatus());
        assertTrue(invoker.canUndo(1L)); // basarisiz geri alma gecmisten silinmez
    }

    @Test void undoIsRefusedWhenAppointmentChangedOutsideTheCommand() {
        invoker.run(new QuoteAppointmentCommand(facade, 1L, 150));
        assertThrows(IllegalStateException.class, () -> invoker.undoLast(1L, "confirmed"));
    }

    @Test void invalidTransitionIsNotRecorded() {
        booking.setStatus("completed");
        assertThrows(IllegalStateException.class, () -> invoker.run(new QuoteAppointmentCommand(facade, 1L, 100)));
        assertTrue(invoker.history(1L).isEmpty());
    }
}
