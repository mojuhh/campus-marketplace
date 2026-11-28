package com.campusmarketplace.db.dao;

import com.campusmarketplace.bl.model.Conversation;
import com.campusmarketplace.bl.repository.ConversationRepository;
import com.campusmarketplace.db.DataAccessException;
import com.campusmarketplace.db.DatabaseManager;
import java.util.List;
import java.util.Optional;

public class ConversationDao implements ConversationRepository {
    private final DatabaseManager db = DatabaseManager.getInstance();

    @Override
    public synchronized Conversation save(Conversation conversation) {
        if (conversation == null) throw new DataAccessException("Cannot save null conversation.");
        if (conversation.getConversationId() <= 0) {
            conversation.setConversationId(db.nextId());
        }
        db.getState().conversations.put(conversation.getConversationId(), conversation);
        db.commit();
        return conversation;
    }

    @Override
    public synchronized Optional<Conversation> findById(int conversationId) {
        return Optional.ofNullable(db.getState().conversations.get(conversationId));
    }

    @Override
    public synchronized Optional<Conversation> findByListingAndBuyer(int listingId, int buyerUserId) {
        return db.getState().conversations.values().stream()
                .filter(c -> c.getListing().getListingId() == listingId && c.getBuyer().getUserId() == buyerUserId)
                .findFirst();
    }

    @Override
    public synchronized List<Conversation> findForUser(int userId) {
        return db.getState().conversations.values().stream()
                .filter(c -> c.getBuyer().getUserId() == userId
                        || (c.getListing().getSeller() != null && c.getListing().getSeller().getUserId() == userId))
                .toList();
    }
}
