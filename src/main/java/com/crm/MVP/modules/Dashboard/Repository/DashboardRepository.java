package com.crm.MVP.modules.Dashboard.Repository;

import com.crm.MVP.modules.Dashboard.Entity.Dashboard;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardRepository {

    private static final String COLLECTION = "dashboard";
    private static final String DOCUMENT = "current";

    private final Firestore firestore;
    private final ObjectMapper objectMapper;

    public DashboardRepository(Firestore firestore, ObjectMapper objectMapper) {
        this.firestore = firestore;
        this.objectMapper = objectMapper;
    }

    public Dashboard save(Dashboard dashboard) {
        try {
            String payload = objectMapper.writeValueAsString(dashboard);
            firestore.collection(COLLECTION).document(DOCUMENT)
                    .set(Map.of("payload", payload)).get();
            return dashboard;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação no Firebase interrompida.", exception);
        } catch (ExecutionException | JsonProcessingException exception) {
            throw new IllegalStateException("Não foi possível salvar o dashboard no Firebase.", exception);
        }
    }

    public Optional<Dashboard> findCurrent() {
        try {
            DocumentSnapshot snapshot = firestore.collection(COLLECTION).document(DOCUMENT).get().get();
            if (!snapshot.exists()) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(snapshot.getString("payload"), Dashboard.class));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação no Firebase interrompida.", exception);
        } catch (ExecutionException | JsonProcessingException exception) {
            throw new IllegalStateException("Não foi possível buscar o dashboard no Firebase.", exception);
        }
    }
}
