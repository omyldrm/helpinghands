package be.kdg.pro3.helpinghands.presentation.controller;

import be.kdg.pro3.helpinghands.domain.Event;
import be.kdg.pro3.helpinghands.domain.Volunteer;
import be.kdg.pro3.helpinghands.presentation.web.UserSessionHistory;
import be.kdg.pro3.helpinghands.service.EventService;
import be.kdg.pro3.helpinghands.service.VolunteerService;
import be.kdg.pro3.helpinghands.presentation.web.VolunteerForm;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/volunteers")
public class VolunteerController {
    private static final Logger logger = LoggerFactory.getLogger(VolunteerController.class);

    private final VolunteerService volunteerService;
    private final UserSessionHistory sessionHistory;
    private final EventService eventService;

    public VolunteerController(VolunteerService volunteerService, UserSessionHistory sessionHistory, EventService eventService) {
        this.volunteerService = volunteerService;
        this.sessionHistory = sessionHistory;
        this.eventService = eventService;
    }

    @GetMapping
    public String showVolunteers(Model model) {
        sessionHistory.addVisit("Volunteers Overview");
        model.addAttribute("volunteers", volunteerService.getAllVolunteers());
        return "volunteers";
    }

    @GetMapping("/add")
    public String showAddVolunteerForm(Model model) {
        sessionHistory.addVisit("Add Volunteer");
        model.addAttribute("volunteerForm", new VolunteerForm());
        return "add-volunteers";
    }

    @PostMapping("/add")
    public String submitAddVolunteer(@Valid @ModelAttribute("volunteerForm") VolunteerForm volunteerForm,
                                     BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            bindingResult.getAllErrors().forEach(error -> logger.warn("Validation error on volunteer form: {}", error));
            return "add-volunteers";
        }

        logger.info("Adding volunteer: {} {}", volunteerForm.getFirstName(), volunteerForm.getLastName());
        Volunteer volunteer = new Volunteer(
                volunteerForm.getFirstName(),
                volunteerForm.getLastName(),
                volunteerForm.getEmail(),
                volunteerForm.getBirthDate(),
                volunteerForm.isStudent(),
                volunteerForm.getAvatarUrl()
        );
        volunteerService.addVolunteer(volunteer);
        logger.info("Volunteer '{} {}' added successfully", volunteerForm.getFirstName(), volunteerForm.getLastName());
        return "redirect:/volunteers";
    }

    @GetMapping("/{id}")
    public String showVolunteerDetail(@PathVariable("id") Long id, Model model) {
        sessionHistory.addVisit("Volunteer Details");
        Volunteer volunteer = volunteerService.getVolunteersById(id).orElseThrow(()
                -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Volunteer not found"));
        List<Event> events = eventService.getEventsByVolunteer(id);
        model.addAttribute("volunteer", volunteer);
        model.addAttribute("events", events);
        model.addAttribute("allEvents", eventService.getAllEvents());
        return "volunteer-details";
    }

    @PostMapping("/{id}/delete")
    public String deleteVolunteer(@PathVariable("id") Long id) {
        logger.info("Deleting volunteer with id {}", id);
        volunteerService.deleteVolunteer(id);
        return "redirect:/events";
    }

    @PostMapping("/{id}/events")
    public String assignToEvent(@PathVariable("id") Long id, @RequestParam("eventId") Long eventId, Model model) {
        try {
            eventService.registerVolunteer(eventId, id);
        } catch (IllegalArgumentException e) {
            Volunteer volunteer = volunteerService.getVolunteersById(id).orElseThrow(()
                    -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Volunteer not found"));
            model.addAttribute("error", e.getMessage());
            model.addAttribute("volunteer", volunteer);
            model.addAttribute("events", eventService.getEventsByVolunteer(id));
            model.addAttribute("allEvents", eventService.getAllEvents());
            return "volunteer-details";
        }
        return "redirect:/volunteers/" + id;
    }
}