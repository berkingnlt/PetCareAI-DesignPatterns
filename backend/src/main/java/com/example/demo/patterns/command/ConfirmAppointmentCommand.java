package com.example.demo.patterns.command;

import com.example.demo.model.Appointment;
import com.example.demo.patterns.facade.AppointmentFacade;

// GoF Command - ConcreteCommand: musterinin teklifi onaylamasi (quoted -> confirmed).
// Musterinin kararidir; veteriner panelinden geri alinamaz.
public class ConfirmAppointmentCommand extends AbstractAppointmentCommand {
    public ConfirmAppointmentCommand(AppointmentFacade receiver, Long appointmentId) {
        super(receiver, appointmentId);
    }

    @Override public String name() { return "Müşteri onayı"; }
    @Override public boolean isUndoable() { return false; }
    @Override protected Appointment doExecute() { return receiver.confirm(appointmentId); }
}
