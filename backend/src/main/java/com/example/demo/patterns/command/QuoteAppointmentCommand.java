package com.example.demo.patterns.command;

import com.example.demo.model.Appointment;
import com.example.demo.patterns.facade.AppointmentFacade;

// GoF Command - ConcreteCommand: veterinerin fiyat teklifi (pending -> quoted).
// Geri alma: teklif silinir, randevu tekrar "pending" olur.
public class QuoteAppointmentCommand extends AbstractAppointmentCommand {
    private final double price;

    public QuoteAppointmentCommand(AppointmentFacade receiver, Long appointmentId, double price) {
        super(receiver, appointmentId);
        this.price = price;
    }

    @Override public String name() { return "Fiyat teklifi (" + price + " TL)"; }
    @Override protected Appointment doExecute() { return receiver.quote(appointmentId, price); }
}
