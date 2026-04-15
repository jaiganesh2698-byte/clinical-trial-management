package com.ctms;

import com.ctms.config.JdbcConfig;
import com.ctms.db.DataSourceFactory;
import com.ctms.db.SchemaBootstrap;
import com.ctms.model.Investigator;
import com.ctms.model.Participant;
import com.ctms.model.Site;
import com.ctms.model.Trial;
import com.ctms.model.VisitSchedule;
import com.ctms.repository.InvestigatorRepository;
import com.ctms.repository.ParticipantRepository;
import com.ctms.repository.SiteRepository;
import com.ctms.repository.TrialRepository;
import com.ctms.repository.VisitRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Console front-end for the Clinical Trial Management System. All persistence uses JDBC.
 */
public final class CtmsApplication {

    public static void main(String[] args) {
        try {
            new CtmsApplication().run();
        } catch (Exception e) {
            System.err.println("Fatal: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private final Scanner in = new Scanner(System.in);
    private TrialRepository trials;
    private SiteRepository sites;
    private InvestigatorRepository investigators;
    private ParticipantRepository participants;
    private VisitRepository visits;

    private void run() throws SQLException, IOException {
        JdbcConfig cfg = JdbcConfig.load();
        DataSourceFactory ds = new DataSourceFactory(cfg);
        try (var conn = ds.getConnection()) {
            new SchemaBootstrap().apply(conn);
        }

        this.trials = new TrialRepository(ds);
        this.sites = new SiteRepository(ds);
        this.investigators = new InvestigatorRepository(ds);
        this.participants = new ParticipantRepository(ds);
        this.visits = new VisitRepository(ds);

        System.out.println("Clinical Trial Management System (JDBC, H2 database engine)");
        menuLoop();
    }

    private void menuLoop() throws SQLException {
        while (true) {
            System.out.println("""
                    
                    --- Main menu ---
                    1) List trials
                    2) Register trial
                    3) Update trial status
                    4) List sites for a trial
                    5) Add site
                    6) Add investigator to site
                    7) List investigators at site
                    8) Enroll participant
                    9) List participants for trial
                    10) Update participant status
                    11) Schedule visit
                    12) List visits for participant
                    13) Mark visit completed
                    0) Exit
                    Choice:\s""");
            String line = in.nextLine().trim();
            switch (line) {
                case "1" -> listTrials();
                case "2" -> registerTrial();
                case "3" -> updateTrialStatus();
                case "4" -> listSites();
                case "5" -> addSite();
                case "6" -> addInvestigator();
                case "7" -> listInvestigators();
                case "8" -> enrollParticipant();
                case "9" -> listParticipants();
                case "10" -> updateParticipantStatus();
                case "11" -> scheduleVisit();
                case "12" -> listVisits();
                case "13" -> completeVisit();
                case "0" -> {
                    System.out.println("Goodbye.");
                    return;
                }
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private void listTrials() throws SQLException {
        for (Trial t : trials.findAll()) {
            System.out.println(t);
        }
    }

    private void registerTrial() throws SQLException {
        String protocol = prompt("Protocol number");
        String title = prompt("Title");
        String phase = prompt("Phase (e.g. Phase II)");
        String status = prompt("Status (PLANNED, ACTIVE, COMPLETED, SUSPENDED)");
        LocalDate start = parseDateOrNull(prompt("Start date (yyyy-MM-dd or empty)"));
        LocalDate end = parseDateOrNull(prompt("End date (yyyy-MM-dd or empty)"));
        long id = trials.insert(new Trial(null, protocol, title, phase, status, start, end));
        System.out.println("Created trial id=" + id);
    }

    private void updateTrialStatus() throws SQLException {
        long id = Long.parseLong(prompt("Trial id"));
        String status = prompt("New status");
        int n = trials.updateStatus(id, status);
        System.out.println("Updated rows: " + n);
    }

    private void listSites() throws SQLException {
        long trialId = Long.parseLong(prompt("Trial id"));
        for (Site s : sites.findByTrialId(trialId)) {
            System.out.println(s);
        }
    }

    private void addSite() throws SQLException {
        long trialId = Long.parseLong(prompt("Trial id"));
        String name = prompt("Site name");
        String country = prompt("Country");
        long id = sites.insert(new Site(null, trialId, name, country));
        System.out.println("Created site id=" + id);
    }

    private void addInvestigator() throws SQLException {
        long siteId = Long.parseLong(prompt("Site id"));
        String name = prompt("Full name");
        String email = prompt("Email");
        long id = investigators.insert(new Investigator(null, siteId, name, email));
        System.out.println("Created investigator id=" + id);
    }

    private void listInvestigators() throws SQLException {
        long siteId = Long.parseLong(prompt("Site id"));
        for (Investigator i : investigators.findBySiteId(siteId)) {
            System.out.println(i);
        }
    }

    private void enrollParticipant() throws SQLException {
        long trialId = Long.parseLong(prompt("Trial id"));
        long siteId = Long.parseLong(prompt("Site id"));
        String code = prompt("Subject code (unique per trial)");
        LocalDate enrolled = parseDateOrNull(prompt("Enrollment date (yyyy-MM-dd or empty)"));
        String status = prompt("Status (e.g. SCREENING, ENROLLED)");
        long id = participants.insert(new Participant(null, trialId, siteId, code, enrolled, status));
        System.out.println("Created participant id=" + id);
    }

    private void listParticipants() throws SQLException {
        long trialId = Long.parseLong(prompt("Trial id"));
        for (Participant p : participants.findByTrialId(trialId)) {
            System.out.println(p);
        }
    }

    private void updateParticipantStatus() throws SQLException {
        long id = Long.parseLong(prompt("Participant id"));
        String status = prompt("New status");
        int n = participants.updateStatus(id, status);
        System.out.println("Updated rows: " + n);
    }

    private void scheduleVisit() throws SQLException {
        long participantId = Long.parseLong(prompt("Participant id"));
        String label = prompt("Visit label (e.g. Screening, Day 28)");
        LocalDate scheduled = parseDateOrNull(prompt("Scheduled date (yyyy-MM-dd or empty)"));
        String notes = prompt("Notes (optional)");
        long id = visits.insert(new VisitSchedule(null, participantId, label, scheduled, null, notes.isEmpty() ? null : notes));
        System.out.println("Scheduled visit id=" + id);
    }

    private void listVisits() throws SQLException {
        long participantId = Long.parseLong(prompt("Participant id"));
        for (VisitSchedule v : visits.findByParticipantId(participantId)) {
            System.out.println(v);
        }
    }

    private void completeVisit() throws SQLException {
        long visitId = Long.parseLong(prompt("Visit id"));
        LocalDate done = parseDateOrNull(prompt("Completed date (yyyy-MM-dd)"));
        if (done == null) {
            done = LocalDate.now();
        }
        int n = visits.markCompleted(visitId, done);
        System.out.println("Updated rows: " + n);
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return in.nextLine();
    }

    private static LocalDate parseDateOrNull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return LocalDate.parse(s.trim());
    }
}
