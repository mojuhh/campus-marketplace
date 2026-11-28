package com.campusmarketplace.bl.controller;

import com.campusmarketplace.bl.model.Conversation;
import com.campusmarketplace.bl.model.Listing;
import com.campusmarketplace.bl.model.Message;
import com.campusmarketplace.bl.model.Student;
import com.campusmarketplace.bl.repository.ConversationRepository;
import java.util.List;

/**
 * GRASP Controller for buyer-seller messaging.
 */
public class MessagingController {
    private final ConversationRepository convRepo;
    private final NotificationService notificationService;

    public MessagingController(ConversationRepository convRepo, NotificationService notificationService) {
        this.convRepo = convRepo;
        this.notificationService = notificationService;
    }

    public Conversation startOrGetConversation(Student buyer, Listing listing) {
        if (buyer == null || listing == null) throw new IllegalArgumentException("Buyer and listing are required.");
        return convRepo.findByListingAndBuyer(listing.getListingId(), buyer.getUserId())
                .orElseGet(() -> convRepo.save(buyer.startConversation(listing)));
    }

    public Message sendMessage(Conversation conv, Student sender, String text) {
        if (conv == null) throw new IllegalArgumentException("Select a conversation first.");
        Message msg = conv.addMessage(sender, text);
        convRepo.save(conv);
        Student recipient = (conv.getBuyer().getUserId() == sender.getUserId())
                ? conv.getListing().getSeller()
                : conv.getBuyer();
        if (recipient != null && recipient.getUserId() != sender.getUserId()) {
            notificationService.notifyUser(recipient,
                    "New message from " + sender.getName() + " about " + conv.getListing().getTitle() + ".");
        }
        return msg;
    }

    public List<Conversation> getConversationsFor(Student user) {
        if (user == null) return List.of();
        return convRepo.findForUser(user.getUserId());
    }
}
