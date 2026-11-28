package com.campusmarketplace.bl.repository;

import com.campusmarketplace.bl.model.Conversation;
import java.util.List;
import java.util.Optional;

public interface ConversationRepository {
    Conversation save(Conversation conversation);
    Optional<Conversation> findById(int conversationId);
    Optional<Conversation> findByListingAndBuyer(int listingId, int buyerUserId);
    List<Conversation> findForUser(int userId);
}
