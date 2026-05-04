package com.resumeforge.service;

import com.resumeforge.exception.SessionNotFoundException;
import com.resumeforge.model.GeneratedResume;
import com.resumeforge.model.ResumeSession;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SessionStoreService {

  private static final Duration TTL = Duration.ofHours(2);

  private final Map<String, ResumeSession> sessions = new ConcurrentHashMap<>();
  private final Map<String, String> resumeIdToSessionId = new ConcurrentHashMap<>();

  public void save(ResumeSession session) {
    evictIfExpired(session.getSessionId());
    sessions.put(session.getSessionId(), session);
  }

  public ResumeSession requireSession(String sessionId) {
    evictIfExpired(sessionId);
    ResumeSession s = sessions.get(sessionId);
    if (s == null) {
      throw new SessionNotFoundException();
    }
    return s;
  }

  public ResumeSession requireByResumeId(String resumeId) {
    String sid = resumeIdToSessionId.get(resumeId);
    if (sid == null) {
      throw new SessionNotFoundException();
    }
    return requireSession(sid);
  }

  public void attachGenerated(String sessionId, String resumeId, GeneratedResume resume) {
    ResumeSession s = requireSession(sessionId);
    s.setResumeId(resumeId);
    s.setGeneratedResume(resume);
    resumeIdToSessionId.put(resumeId, sessionId);
  }

  public void updateGeneratedResume(String resumeId, GeneratedResume resume) {
    ResumeSession s = requireByResumeId(resumeId);
    s.setGeneratedResume(resume);
  }

  private void evictIfExpired(String sessionId) {
    ResumeSession s = sessions.get(sessionId);
    if (s == null) {
      return;
    }
    if (Instant.now().isAfter(s.getCreatedAt().plus(TTL))) {
      removeSession(sessionId);
    }
  }

  private void removeSession(String sessionId) {
    ResumeSession removed = sessions.remove(sessionId);
    if (removed != null) {
      if (removed.getResumeId() != null) {
        resumeIdToSessionId.remove(removed.getResumeId());
      }
      deleteQuietly(removed);
    }
  }

  private void deleteQuietly(ResumeSession s) {
    try {
      if (s.getSavedFilePath() != null) {
        Files.deleteIfExists(s.getSavedFilePath());
      }
    } catch (IOException e) {
      log.debug("Could not delete upload file: {}", e.getMessage());
    }
  }

  @Scheduled(fixedDelay = 900_000)
  public void evictExpired() {
    Instant cutoff = Instant.now().minus(TTL);
    Iterator<Map.Entry<String, ResumeSession>> it = sessions.entrySet().iterator();
    while (it.hasNext()) {
      Map.Entry<String, ResumeSession> e = it.next();
      if (e.getValue().getCreatedAt().isBefore(cutoff)) {
        String rid = e.getValue().getResumeId();
        if (rid != null) {
          resumeIdToSessionId.remove(rid);
        }
        deleteQuietly(e.getValue());
        it.remove();
      }
    }
  }

}
