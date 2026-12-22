package com.oncallarena.service;

import com.oncallarena.dto.IncidentJsonDto;
import com.oncallarena.entity.*;
import com.oncallarena.repository.FactRepository;
import com.oncallarena.repository.IncidentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class IncidentLoaderService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(IncidentLoaderService.class);
    private final IncidentRepository incidentRepository;
    private final FactRepository factRepository;
    private final ObjectMapper objectMapper;

    public IncidentLoaderService(
            IncidentRepository incidentRepository,
            FactRepository factRepository,
            ObjectMapper objectMapper) {
        this.incidentRepository = incidentRepository;
        this.factRepository = factRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath:incidents/*.json");
        for (Resource res : resources) {
            IncidentJsonDto dto = objectMapper.readValue(res.getInputStream(), IncidentJsonDto.class);
            if (incidentRepository.existsBySlug(dto.slug())) {
                continue;
            }
            saveIncident(dto);
            log.info("Loaded starter incident: {}", dto.slug());
        }
    }

    private void saveIncident(IncidentJsonDto dto) {
        Incident incident = new Incident();
        incident.setSlug(dto.slug());
        incident.setTitle(dto.title());
        incident.setAlert(dto.alert());
        incident.setTopic(dto.topic());
        incident.setDifficulty(Incident.Difficulty.valueOf(dto.difficulty().toUpperCase()));
        incident.setExplanation(dto.explanation());
        incident.setPublished(dto.published());

        for (var h : dto.hints()) {
            Hint hint = new Hint();
            hint.setIncident(incident);
            hint.setLevel(h.level());
            hint.setCost(h.cost());
            hint.setText(h.text());
            incident.getHints().add(hint);
        }
        for (var c : dto.causes()) {
            incident.getOptions().add(toOption(incident, IncidentOption.OptionKind.CAUSE, c));
        }
        for (var f : dto.fixes()) {
            incident.getOptions().add(toOption(incident, IncidentOption.OptionKind.FIX, f));
        }
        for (var cl : dto.clues()) {
            Clue clue = new Clue();
            clue.setIncident(incident);
            clue.setType(Clue.ClueType.valueOf(cl.type().toUpperCase()));
            clue.setContent(cl.content());
            clue.setKey(cl.key());
            incident.getClues().add(clue);
        }

        Incident saved = incidentRepository.save(incident);
        for (int i = 0; i < dto.clues().size(); i++) {
            Fact fact = new Fact();
            fact.setIncident(saved);
            fact.setClue(saved.getClues().get(i));
            fact.setText(dto.clues().get(i).fact());
            factRepository.save(fact);
        }
    }

    private IncidentOption toOption(Incident incident, IncidentOption.OptionKind kind, IncidentJsonDto.OptionJson o) {
        IncidentOption opt = new IncidentOption();
        opt.setIncident(incident);
        opt.setKind(kind);
        opt.setText(o.text());
        opt.setCorrect(o.correct());
        return opt;
    }
}