package chinhtran.JWTServerApp.consts;

/**
 * Keys of messages.properties.
 *
 * <p>Use these constants instead of string literals, so a typo becomes a compile error and every
 * usage of a message can be found with "Find usages". The Javadoc of each constant shows the
 * default (English) text; {0}, {1}, ... are the message arguments.
 *
 * <p>Keep this class and messages.properties in sync: every constant must have a key in the file
 * (and in every messages_xx.properties translation).
 *
 * <p>Example: throw new BusinessException(MessageKeys.Booking.TABLE_ALREADY_BOOKED);
 * messages.get(MessageKeys.Role.CODE_DUPLICATE, code, appCode);
 */
public final class MessageKeys {

  private MessageKeys() {}

  // ------------------------------------------------------------------
  // Common (Guard, not-found, exception handler)
  // ------------------------------------------------------------------
  public static final class Common {
    private Common() {}

    /** {0} is required */
    public static final String REQUIRED = "common.required";

    /** {0} must be 2-50 characters (A-Z, 0-9, _) and start with a letter */
    public static final String CODE_INVALID = "common.code.invalid";

    /** Email is not valid */
    public static final String EMAIL_INVALID = "common.email.invalid";

    /** {0} not found with id {1} */
    public static final String NOT_FOUND = "common.notFound";

    /** The record was modified by someone else. Please reload and retry. */
    public static final String CONCURRENT_UPDATE = "common.concurrentUpdate";

    /** Database error */
    public static final String DATABASE_ERROR = "common.databaseError";

    /** Something went wrong */
    public static final String SYSTEM_ERROR = "common.systemError";

    /** Data was updated. */
    public static final String HANTAI_ERROR = "common.hantaiError";
  }

  // ------------------------------------------------------------------
  // Entity names (argument {0} of Common.NOT_FOUND)
  // ------------------------------------------------------------------
  public static final class Entity {
    private Entity() {}

    /** Restaurant */
    public static final String RESTAURANT = "entity.restaurant";

    /** Table */
    public static final String RESTAURANT_TABLE = "entity.restaurantTable";

    /** Menu */
    public static final String MENU = "entity.menu";

    /** Menu category */
    public static final String MENU_CATEGORY = "entity.menuCategory";

    /** Menu item */
    public static final String MENU_ITEM = "entity.menuItem";

    /** Customer */
    public static final String CUSTOMER = "entity.customer";

    /** Booking */
    public static final String BOOKING = "entity.booking";

    /** Contact message */
    public static final String CONTACT_MESSAGE = "entity.contactMessage";

    /** App */
    public static final String APP = "entity.app";

    /** Role */
    public static final String ROLE = "entity.role";

    /** User */
    public static final String USER = "entity.user";

    /** User app membership */
    public static final String USER_APP = "entity.userApp";
  }

  // ------------------------------------------------------------------
  // Field labels (argument {0} of Common.REQUIRED and Common.CODE_INVALID)
  // ------------------------------------------------------------------
  public static final class Field {
    private Field() {}

    /** Keyword */
    public static final String KEYWORD = "field.keyword";

    /** Status */
    public static final String STATUS = "field.status";

    /** Date */
    public static final String DATE = "field.date";

    /** From */
    public static final String FROM = "field.from";

    /** To */
    public static final String TO = "field.to";

    /** Pageable */
    public static final String PAGEABLE = "field.pageable";

    /** Restaurant */
    public static final String RESTAURANT = "field.restaurant";

    /** Restaurant name */
    public static final String RESTAURANT_NAME = "field.restaurant.name";

    /** Opening hours */
    public static final String OPENING_HOURS = "field.openingHours";

    /** Day of week */
    public static final String DAY_OF_WEEK = "field.dayOfWeek";

    /** Open time */
    public static final String OPEN_TIME = "field.openTime";

    /** Close time */
    public static final String CLOSE_TIME = "field.closeTime";

    /** Table number */
    public static final String TABLE_NUMBER = "field.tableNumber";

    /** Menu name */
    public static final String MENU_NAME = "field.menu.name";

    /** Category name */
    public static final String CATEGORY_NAME = "field.category.name";

    /** Menu item */
    public static final String ITEM = "field.item";

    /** Item name */
    public static final String ITEM_NAME = "field.item.name";

    /** Price */
    public static final String PRICE = "field.price";

    /** Customer */
    public static final String CUSTOMER = "field.customer";

    /** Full name */
    public static final String CUSTOMER_FULL_NAME = "field.customer.fullName";

    /** Phone */
    public static final String CUSTOMER_PHONE = "field.customer.phone";

    /** Booking request */
    public static final String BOOKING_REQUEST = "field.booking.request";

    /** Booking time */
    public static final String BOOKING_TIME = "field.booking.time";

    /** Start time */
    public static final String BOOKING_START_TIME = "field.booking.startTime";

    /** Party size */
    public static final String BOOKING_PARTY_SIZE = "field.booking.partySize";

    /** Booking code */
    public static final String BOOKING_CODE = "field.booking.code";

    /** Name */
    public static final String CONTACT_NAME = "field.contact.name";

    /** Email */
    public static final String CONTACT_EMAIL = "field.contact.email";

    /** Subject */
    public static final String CONTACT_SUBJECT = "field.contact.subject";

    /** Message */
    public static final String CONTACT_MESSAGE = "field.contact.message";

    /** Reply */
    public static final String CONTACT_REPLY = "field.contact.reply";

    /** App id */
    public static final String APP_ID = "field.app.id";

    /** App code */
    public static final String APP_CODE = "field.app.code";

    /** App name */
    public static final String APP_NAME = "field.app.name";

    /** Role id */
    public static final String ROLE_ID = "field.role.id";

    /** Role code */
    public static final String ROLE_CODE = "field.role.code";

    /** Role name */
    public static final String ROLE_NAME = "field.role.name";

    /** User id */
    public static final String USER_ID = "field.user.id";
  }

  // ------------------------------------------------------------------
  // Apps
  // ------------------------------------------------------------------
  public static final class App {
    private App() {}

    /** App code {0} already exists */
    public static final String CODE_DUPLICATE = "app.code.duplicate";

    /** App not found with code {0} */
    public static final String NOT_FOUND_BY_CODE = "app.notFoundByCode";

    /** App {0} is not active */
    public static final String INACTIVE = "app.inactive";

    /** System app (id {0}) cannot be deactivated */
    public static final String DEACTIVATE_SYSTEM = "app.deactivate.system";

    /** System app (id {0}) cannot be deleted */
    public static final String DELETE_SYSTEM = "app.delete.system";

    /** App still has {0} user(s); revoke their access first */
    public static final String DELETE_HAS_USERS = "app.delete.hasUsers";
  }

  // ------------------------------------------------------------------
  // Roles
  // ------------------------------------------------------------------
  public static final class Role {
    private Role() {}

    /** Role {0} already exists in app {1} */
    public static final String CODE_DUPLICATE = "role.code.duplicate";

    /** Role {0} not found in app {1} */
    public static final String NOT_FOUND_IN_APP = "role.notFoundInApp";

    /** System role {0} cannot be deleted */
    public static final String DELETE_SYSTEM = "role.delete.system";

    /** Role {0} is assigned to {1} membership(s); remove it from them first */
    public static final String DELETE_IN_USE = "role.delete.inUse";

    /** Role {0} does not belong to app {1} */
    public static final String WRONG_APP = "role.wrongApp";

    /** Some roles do not exist or belong to another app */
    public static final String INVALID_SELECTION = "role.invalidSelection";
  }

  // ------------------------------------------------------------------
  // User-app memberships
  // ------------------------------------------------------------------
  public static final class UserApp {
    private UserApp() {}

    /** User already has access to app {0} */
    public static final String ACCESS_DUPLICATE = "userapp.access.duplicate";

    /** User {0} has no access to app {1} */
    public static final String NOT_FOUND = "userapp.notFound";

    /** User {0} has no active access to app {1} */
    public static final String ACCESS_DENIED = "userapp.access.denied";

    /** Membership in the system app (id {0}) cannot be suspended */
    public static final String SUSPEND_SYSTEM = "userapp.suspend.system";
  }

  // ------------------------------------------------------------------
  // User
  // ------------------------------------------------------------------
  public static final class User {
    private User() {}

    /** User id {0} already exists */
    public static final String ID_DUPLICATE = "user.id.duplicate";

    /** User name {0} already exists */
    public static final String USERNAME_DUPLICATE = "user.username.duplicate";

    /** User name {0} is not exists */
    public static final String USERNAME_INEXISTS = "user.username.inexists";

    /** Password and confirm are match. */
    public static final String PASSWORD_CONFIRM_ERROR = "user.password.confirm.error";
  }

  // ------------------------------------------------------------------
  // Authentication
  // ------------------------------------------------------------------
  public static final class Authentication {
    private Authentication() {}

    /** UserName or password is wrong. */
    public static final String LOGIN_FAIL = "authentication.login.fail";

    /** Token is expired. */
    public static final String TOKEN_EXPIRED = "authentication.token.expired";

    /** Token is invalid. */
    public static final String TOKEN_INVALID = "authentication.token.invalid";
  }
}
