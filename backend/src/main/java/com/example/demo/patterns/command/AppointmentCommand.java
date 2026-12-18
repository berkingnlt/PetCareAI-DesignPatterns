package com.example.demo.patterns.command;

import com.example.demo.model.Appointment;

// GoF Command - Command: a randevu islemi (fiyat ver, onayla, reddet, tamamla) nesne olarak paketlenir.
public interface AppointmentCommand {
    /** Komutun hedefledigi randevu. */
    Long appointmentId();

    /** Gecmis listesinde gorunen Turkce islem adi. */
    String name();

    /** Islemi uygular ve randevunun yeni halini dondurur. */
    Appointment execute();

    /** Islemi geri alir. Geri alinamayan komutlar IllegalStateException firlatir. */
    Appointment undo();

    /** Bu komut geri alinabilir mi? (Musteri onayi gibi karsi tarafin kararlari geri alinamaz.) */
    boolean isUndoable();

    /** execute() oncesindeki durum (gecmis kaydi icin). */
    String previousStatus();

    /** execute() sonrasinda randevunun ulastigi durum; geri alma oncesi tutarlilik kontrolu icin. */
    String resultStatus();
}
