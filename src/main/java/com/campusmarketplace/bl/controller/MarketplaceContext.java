package com.campusmarketplace.bl.controller;

import com.campusmarketplace.bl.strategy.Sha256PasswordHasher;
import com.campusmarketplace.db.dao.ConversationDao;
import com.campusmarketplace.db.dao.ListingDao;
import com.campusmarketplace.db.dao.NotificationDao;
import com.campusmarketplace.db.dao.OfferDao;
import com.campusmarketplace.db.dao.ReferenceDataDao;
import com.campusmarketplace.db.dao.ReportDao;
import com.campusmarketplace.db.dao.TransactionDao;
import com.campusmarketplace.db.dao.UserDao;

/**
 * GoF Singleton & Composition Root wiring DB DAOs to BL Controllers.
 * Keeps UI decoupled from DB implementation details.
 */
public final class MarketplaceContext {
    private static volatile MarketplaceContext instance;

    private final AuthController authController;
    private final ListingController listingController;
    private final OfferController offerController;
    private final TransactionController transactionController;
    private final MessagingController messagingController;
    private final AdminController adminController;
    private final NotificationService notificationService;

    private MarketplaceContext() {
        UserDao userDao = new UserDao();
        ListingDao listingDao = new ListingDao();
        OfferDao offerDao = new OfferDao();
        TransactionDao txDao = new TransactionDao();
        ConversationDao convDao = new ConversationDao();
        ReportDao reportDao = new ReportDao();
        NotificationDao notifDao = new NotificationDao();
        ReferenceDataDao refDao = new ReferenceDataDao();

        this.notificationService = new NotificationService(notifDao);
        this.authController = new AuthController(userDao, new Sha256PasswordHasher());
        this.listingController = new ListingController(listingDao, refDao);
        this.offerController = new OfferController(offerDao, listingDao, notificationService);
        this.transactionController = new TransactionController(txDao, listingDao, offerDao, userDao, notificationService);
        this.messagingController = new MessagingController(convDao, notificationService);
        this.adminController = new AdminController(reportDao, userDao, listingDao, notificationService);
    }

    public static MarketplaceContext getInstance() {
        if (instance == null) {
            synchronized (MarketplaceContext.class) {
                if (instance == null) instance = new MarketplaceContext();
            }
        }
        return instance;
    }

    public AuthController auth() { return authController; }
    public ListingController listings() { return listingController; }
    public OfferController offers() { return offerController; }
    public TransactionController transactions() { return transactionController; }
    public MessagingController messaging() { return messagingController; }
    public AdminController admin() { return adminController; }
    public NotificationService notifications() { return notificationService; }
}
