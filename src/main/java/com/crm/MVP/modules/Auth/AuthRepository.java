package com.crm.MVP.modules.Auth;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.DocumentSnapshot;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.springframework.stereotype.Repository;

@Repository
public class AuthRepository {
    private static final String COLLECTION = "auth_users";
    private final Firestore firestore;

    public AuthRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public Optional<AuthUser> findByEmail(String email) {
        try {
            var documents = firestore.collection(COLLECTION)
                    .whereEqualTo("email", email.trim().toLowerCase())
                    .limit(1)
                    .get()
                    .get()
                    .getDocuments();
            return documents.isEmpty()
                    ? Optional.empty()
                    : Optional.of(fromDocument(documents.getFirst()));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação no Firebase interrompida.", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Não foi possível consultar o usuário.", exception);
        }
    }

    public AuthUser save(AuthUser user) {
        try {
            Map<String, Object> document = new HashMap<>();
            document.put("id", user.id());
            document.put("name", user.name());
            document.put("email", user.email());
            document.put("passwordHash", user.passwordHash());
            document.put("role", user.role());
            document.put("avatar", user.avatar());
            firestore.collection(COLLECTION).document(user.id()).set(document).get();
            return user;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação no Firebase interrompida.", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Não foi possível salvar o usuário.", exception);
        }
    }

    public AuthUser findById(String id) {
        try {
            DocumentSnapshot snapshot = firestore.collection(COLLECTION)
                    .document(id)
                    .get()
                    .get();
            return snapshot.exists() ? fromDocument(snapshot) : null;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Operação no Firebase interrompida.", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Não foi possível consultar o usuário.", exception);
        }
    }

    private AuthUser fromDocument(DocumentSnapshot snapshot) {
        return new AuthUser(
                snapshot.getId(),
                snapshot.getString("name"),
                snapshot.getString("email"),
                snapshot.getString("passwordHash"),
                snapshot.getString("role") == null ? "agent" : snapshot.getString("role"),
                snapshot.getString("avatar"));
    }
}
