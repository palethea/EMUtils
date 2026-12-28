package net.emutils.client.emutils.util;

import net.emutils.client.emutils.text.EmUtilsChatPrefix;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

public final class EMUtilsTexts {

    public static final String NAME = "emutils.name";
    public static final String OPTIONS_BUTTON = "emutils.options.button";

    public static final String HUB_MODERN_TITLE = "emutils.hub.modern_title";
    public static final String UI_TAGLINE = "emutils.ui.tagline";
    public static final String UI_SEARCH = "emutils.ui.search";
    public static final String UI_ALL = "emutils.ui.all";
    public static final String UI_NO_RESULTS = "emutils.ui.no_results";
    public static final String UI_OPEN = "emutils.ui.open";
    public static final String UI_RESET = "emutils.ui.reset";
    public static final String UI_NOTHING_TO_SET_UP = "emutils.ui.nothing_to_set_up";
    public static final String UI_KEYBINDS = "emutils.ui.keybinds";
    public static final String UI_PRESS_KEY = "emutils.ui.press_key";
    public static final String UI_NOT_BOUND = "emutils.ui.not_bound";
    public static final String UI_NEEDS_MOD = "emutils.ui.needs_mod";
    public static final String HUB_MAP = "emutils.hub.map";
    public static final String HUB_FEATURE_MAP_DESC = "emutils.hub.feature.map.desc";
    public static final String HUB_MAP_CAVES = "emutils.hub.map_caves";
    public static final String HUB_FEATURE_MAP_CAVES_DESC = "emutils.hub.feature.map_caves.desc";
    public static final String HUB_MAP_LOADING = "emutils.hub.map_loading";
    public static final String HUB_FEATURE_MAP_LOADING_DESC = "emutils.hub.feature.map_loading.desc";
    public static final String UI_MAP_SETTINGS_SUBTITLE = "emutils.ui.map_settings.subtitle";
    public static final String UI_MAP_SETTINGS_OPEN_WORLD_MAP = "emutils.ui.map_settings.open_world_map";
    public static final String UI_MAP_SETTINGS_UNFAIR_NOTE = "emutils.ui.map_settings.unfair_note";
    public static final String OPTION_WAYPOINT_EXPLORER_MAP_PREVIEW = "emutils.option.waypoint_explorer_map_preview";
    public static final String WAYPOINT_EXPLORER_MAP_TOOLTIP = "emutils.waypoint.explorer_map.tooltip";
    public static final String WAYPOINT_EXPLORER_MAP_EXISTS = "emutils.waypoint.explorer_map.exists";
    public static final String OPTION_WAYPOINT_XAERO_IMPORT = "emutils.option.waypoint_xaero_import";
    public static final String UI_WAYPOINTS_SECTION_IMPORT = "emutils.ui.waypoints.section.import";
    public static final String WAYPOINT_XAERO_IMPORT_TITLE = "emutils.waypoint.xaero_import.title";
    public static final String WAYPOINT_XAERO_IMPORT_DONE = "emutils.waypoint.xaero_import.done";
    public static final String WAYPOINT_XAERO_IMPORT_FAILED = "emutils.waypoint.xaero_import.failed";
    public static final String OPTION_MAP_LOAD_SPEED = "emutils.option.map_load_speed";
    public static final String MAP_LOAD_SPEED_NORMAL = "emutils.map.load_speed.normal";
    public static final String MAP_LOAD_SPEED_FAST = "emutils.map.load_speed.fast";
    public static final String MAP_LOAD_SPEED_FASTEST = "emutils.map.load_speed.fastest";
    public static final String UI_UNFAIR_OFF = "emutils.ui.unfair_off";
    public static final String UI_SHADER_PACK_ON = "emutils.ui.shader_pack_on";
    public static final String UI_UNFAIR_OFF_ITEM = "emutils.ui.unfair_off_item";
    public static final String UI_UNFAIR_OFF_MESSAGE = "emutils.ui.unfair_off_message";
    public static final String UI_SERVER_OFF_ITEM = "emutils.ui.server_off_item";
    public static final String UI_SERVER_OFF_MESSAGE = "emutils.ui.server_off_message";
    public static final String CHAT_MAP_SERVER_OFF = "emutils.chat.map_server_off";
    public static final String CHAT_LIST_AND = "emutils.chat.list_and";
    public static final String UI_UNFAIR_COVERS = "emutils.ui.unfair_covers";
    public static final String OPTION_UNFAIR_FEATURES = "emutils.option.unfair_features";
    public static final String HUB_FEATURE_UNFAIR_FEATURES_DESC = "emutils.hub.feature.unfair_features.desc";
    public static final String UI_LOADING_DONE = "emutils.ui.loading.done";
    public static final String UI_LOADING_FAILED = "emutils.ui.loading.failed";
    public static final String UI_LOADING_SHADER_NOTE = "emutils.ui.loading.shader_note";
    public static final String UI_LOADING_APPLY_SHADER = "emutils.ui.loading.apply_shader";
    public static final String UI_LOADING_SHADERS_OFF = "emutils.ui.loading.shaders_off";
    public static final String UI_LOADING_SHADERS_OFF_DESC = "emutils.ui.loading.shaders_off_desc";
    public static final String UI_LOADING_RESOURCE_PACKS = "emutils.ui.loading.resource_packs";
    public static final String UI_LOADING_TURNING_ON = "emutils.ui.loading.turning_on";
    public static final String UI_LOADING_TURNING_OFF = "emutils.ui.loading.turning_off";
    public static final String UI_RETRY = "emutils.ui.retry";
    public static final String UI_PACK_MANAGER_OFF = "emutils.ui.pack.off";
    public static final String UI_PACK_META = "emutils.ui.pack.meta";
    public static final String UI_PACK_INSTALLED_COUNT = "emutils.ui.pack.installed_count";
    public static final String UI_PACK_MOST_DOWNLOADED = "emutils.ui.pack.most_downloaded";
    public static final String UI_PACK_RESULTS_FOR = "emutils.ui.pack.results_for";
    public static final String UI_PACK_OPEN_FOLDER = "emutils.ui.pack.open_folder";
    public static final String UI_PACK_SEARCH_MODRINTH = "emutils.ui.pack.search_modrinth";
    public static final String UI_PACK_FILTER_INSTALLED = "emutils.ui.pack.filter_installed";
    public static final String UI_PACK_NO_MATCH = "emutils.ui.pack.no_match";
    public static final String UI_PACK_DOWNLOADING = "emutils.ui.pack.downloading";
    public static final String UI_SCRIPT_COUNT = "emutils.ui.script.count";
    public static final String UI_SCRIPT_FILTER = "emutils.ui.script.filter";
    public static final String UI_SCRIPT_NO_MATCH = "emutils.ui.script.no_match";
    public static final String UI_SCRIPT_PICK = "emutils.ui.script.pick";
    public static final String UI_SCRIPT_STOP = "emutils.ui.script.stop";
    public static final String UI_SCRIPT_CURSOR = "emutils.ui.script.cursor";
    public static final String UI_SCRIPT_READ_ONLY = "emutils.ui.script.read_only";
    public static final String UI_SCRIPT_UNSAVED = "emutils.ui.script.unsaved";
    public static final String UI_SCRIPT_NAME_PLACEHOLDER = "emutils.ui.script.name_placeholder";
    public static final String UI_SCRIPT_KEYBIND_MOVES = "emutils.ui.script.keybind_moves";
    public static final String UI_SCRIPT_KEYBIND_REMOVE = "emutils.ui.script.keybind_remove";
    public static final String UI_HUD_EDITOR_TITLE = "emutils.ui.hud_editor.title";
    public static final String UI_HUD_EDITOR_HINT = "emutils.ui.hud_editor.hint";
    public static final String UI_HUD_EDITOR_RESET_ALL = "emutils.ui.hud_editor.reset_all";
    public static final String UI_HUD_EDITOR_SAVE = "emutils.ui.hud_editor.save";
    public static final String UI_HUD_EDITOR_SIZE = "emutils.ui.hud_editor.size";
    public static final String UI_HUD_EDITOR_OPACITY = "emutils.ui.hud_editor.opacity";
    public static final String UI_HUD_EDITOR_RESET = "emutils.ui.hud_editor.reset";
    public static final String UI_HUD_EDITOR_SHOW = "emutils.ui.hud_editor.show";
    public static final String UI_HUD_EDITOR_SHOW_HIDDEN = "emutils.ui.hud_editor.show_hidden";
    public static final String UI_HUD_EDITOR_SHOW_ALL = "emutils.ui.hud_editor.show_all";
    public static final String UI_HUD_EDITOR_HIDE_ALL = "emutils.ui.hud_editor.hide_all";
    public static final String UI_MASS_DROP_COUNT = "emutils.ui.mass_drop.count";
    public static final String UI_MASS_DROP_COUNT_ONE = "emutils.ui.mass_drop.count_one";
    public static final String UI_MASS_DROP_SEARCH = "emutils.ui.mass_drop.search";
    public static final String UI_MASS_DROP_KEY = "emutils.ui.mass_drop.key";
    public static final String UI_MASS_DROP_LEGIT_DESC = "emutils.ui.mass_drop.legit_desc";
    public static final String UI_MASS_DROP_UNFAIR_DESC = "emutils.ui.mass_drop.unfair_desc";
    public static final String UI_MASS_DROP_EMPTY = "emutils.ui.mass_drop.empty";
    public static final String UI_MASS_DROP_NO_MATCH = "emutils.ui.mass_drop.no_match";
    public static final String UI_MASS_DROP_ADDED = "emutils.ui.mass_drop.added";
    public static final String UI_MASS_DROP_REMOVE = "emutils.ui.mass_drop.remove";
    public static final String UI_MASS_DROP_CARRIED = "emutils.ui.mass_drop.carried";
    public static final String UI_SHORTCUT_NEW = "emutils.ui.shortcut.new";
    public static final String UI_SHORTCUT_EDIT = "emutils.ui.shortcut.edit";
    public static final String UI_SHORTCUT_EDIT_ACTION = "emutils.ui.shortcut.edit_action";
    public static final String UI_SHORTCUT_RUN = "emutils.ui.shortcut.run";
    public static final String UI_SHORTCUT_NEEDS_WORLD = "emutils.ui.shortcut.needs_world";
    public static final String UI_SHORTCUT_NAME = "emutils.ui.shortcut.name";
    public static final String UI_SHORTCUT_NAME_PLACEHOLDER = "emutils.ui.shortcut.name_placeholder";
    public static final String UI_SHORTCUT_TEXT = "emutils.ui.shortcut.text";
    public static final String UI_SHORTCUT_TEXT_PLACEHOLDER = "emutils.ui.shortcut.text_placeholder";
    public static final String UI_SHORTCUT_TEXT_HINT = "emutils.ui.shortcut.text_hint";
    public static final String UI_SHORTCUT_RUNS_COMMAND = "emutils.ui.shortcut.runs_command";
    public static final String UI_SHORTCUT_SENDS_MESSAGE = "emutils.ui.shortcut.sends_message";
    public static final String UI_SHORTCUT_KEYS = "emutils.ui.shortcut.keys";
    public static final String UI_SHORTCUT_CLICK_TO_SET = "emutils.ui.shortcut.click_to_set";
    public static final String UI_SHORTCUT_KEYS_HINT = "emutils.ui.shortcut.keys_hint";
    public static final String UI_SHORTCUT_KEYS_TAKEN = "emutils.ui.shortcut.keys_taken";
    public static final String UI_SHORTCUT_COUNT = "emutils.ui.shortcut.count";
    public static final String UI_SHORTCUT_COUNT_ONE = "emutils.ui.shortcut.count_one";
    public static final String UI_SHORTCUT_DISABLED = "emutils.ui.shortcut.disabled";
    public static final String UI_SHORTCUT_EMPTY = "emutils.ui.shortcut.empty";
    public static final String UI_SHORTCUT_TYPE_COMMAND = "emutils.ui.shortcut.type_command";
    public static final String UI_SHORTCUT_TYPE_MESSAGE = "emutils.ui.shortcut.type_message";
    public static final String UI_SHORTCUT_CLEAR_MESSAGE = "emutils.ui.shortcut.clear_message";
    public static final String UI_SHORTCUT_CLEAR_MESSAGE_ONE = "emutils.ui.shortcut.clear_message_one";
    public static final String UI_SCRIPT_FIND_PLACEHOLDER = "emutils.ui.script.find.placeholder";
    public static final String UI_SCRIPT_FIND_COUNT = "emutils.ui.script.find.count";
    public static final String UI_SCRIPT_FIND_FOUND = "emutils.ui.script.find.found";
    public static final String UI_SCRIPT_FIND_NONE = "emutils.ui.script.find.none";
    public static final String UI_SCRIPT_FIND_PREVIOUS = "emutils.ui.script.find.previous";
    public static final String UI_SCRIPT_FIND_NEXT = "emutils.ui.script.find.next";
    public static final String UI_SCRIPT_FIND_CLOSE = "emutils.ui.script.find.close";
    public static final String UI_SCRIPT_ERROR_LINE = "emutils.ui.script.error.line";
    public static final String UI_SCRIPT_ERROR_GO_TO = "emutils.ui.script.error.go_to";
    public static final String UI_SCRIPT_RENAME = "emutils.ui.script.rename";
    public static final String UI_SCRIPT_RENAME_TOOLTIP = "emutils.ui.script.rename.tooltip";
    public static final String UI_SCRIPT_RENAME_TITLE = "emutils.ui.script.rename.title";
    public static final String UI_SCRIPT_RENAME_MESSAGE = "emutils.ui.script.rename.message";
    public static final String UI_SCRIPT_RENAME_FOLDER_MESSAGE = "emutils.ui.script.rename.folder_message";
    public static final String UI_SCRIPT_RENAME_CONFIRM = "emutils.ui.script.rename.confirm";
    public static final String UI_SCRIPT_RENAMED = "emutils.ui.script.renamed";
    public static final String UI_SCRIPT_NEW_FOLDER = "emutils.ui.script.new_folder";
    public static final String UI_SCRIPT_NEW_FOLDER_HERE = "emutils.ui.script.new_folder.here";
    public static final String UI_SCRIPT_NEW_SCRIPT_HERE = "emutils.ui.script.new_script.here";
    public static final String UI_SCRIPT_NEW_FOLDER_MESSAGE = "emutils.ui.script.new_folder.message";
    public static final String UI_SCRIPT_NEW_FOLDER_PLACEHOLDER = "emutils.ui.script.new_folder.placeholder";
    public static final String UI_SCRIPT_FOLDER_CREATED = "emutils.ui.script.folder_created";
    public static final String UI_SCRIPT_DELETE_FOLDER = "emutils.ui.script.delete_folder";
    public static final String UI_SCRIPT_DELETE_FOLDER_TITLE = "emutils.ui.script.delete_folder.title";
    public static final String UI_SCRIPT_DELETE_FOLDER_MESSAGE = "emutils.ui.script.delete_folder.message";
    public static final String UI_SCRIPT_DELETE_FOLDER_MESSAGE_ONE = "emutils.ui.script.delete_folder.message_one";
    public static final String UI_SCRIPT_DELETE_FOLDER_EMPTY = "emutils.ui.script.delete_folder.empty";
    public static final String UI_SCRIPT_FOLDER_DELETED = "emutils.ui.script.folder_deleted";
    public static final String UI_SCRIPT_RUN = "emutils.ui.script.run";
    public static final String UI_SCRIPT_PYTHON_NOT_WORKING = "emutils.ui.script.python.not_working";
    public static final String UI_SCRIPT_PYTHON_NOT_SET = "emutils.ui.script.python.not_set";
    public static final String UI_SCRIPT_PYTHON_TOO_OLD = "emutils.ui.script.python.too_old";
    public static final String UI_SCRIPT_PYTHON_CONFIGURED = "emutils.ui.script.python.configured";
    public static final String UI_SCRIPT_PYTHON_NO_LINE = "emutils.ui.script.python.no_line";
    public static final String UI_SCRIPT_PYTHON_NONE_FOUND = "emutils.ui.script.python.none_found";
    public static final String UI_SCRIPT_PYTHON_USE = "emutils.ui.script.python.use";
    public static final String UI_SCRIPT_PYTHON_SEARCHING = "emutils.ui.script.python.searching";
    public static final String UI_SCRIPT_PYTHON_GET = "emutils.ui.script.python.get";
    public static final String UI_SCRIPT_PYTHON_FIXED = "emutils.ui.script.python.fixed";
    public static final String UI_COPY_IMAGE = "emutils.ui.gallery.copy_image";
    public static final String UI_OPEN_IN_VIEWER = "emutils.ui.gallery.open_in_viewer";
    public static final String UI_SHOW_IN_FOLDER = "emutils.ui.gallery.show_in_folder";
    public static final String UI_OPEN_SCREENSHOTS_FOLDER = "emutils.ui.gallery.open_folder";
    public static final String UI_SORT_NEWEST = "emutils.ui.gallery.sort_newest";
    public static final String UI_SORT_OLDEST = "emutils.ui.gallery.sort_oldest";
    public static final String UI_SCREENSHOT_COUNT = "emutils.ui.gallery.count";
    public static final String UI_SCREENSHOT_COUNT_ONE = "emutils.ui.gallery.count_one";
    public static final String UI_CANT_READ_SCREENSHOT = "emutils.ui.gallery.cant_read";
    public static final String UI_CLOSE = "emutils.ui.close";
    public static final String UI_PREVIOUS = "emutils.ui.previous";
    public static final String UI_NEXT = "emutils.ui.next";
    public static final String UI_POSITION_OF = "emutils.ui.position_of";
    public static final String UI_ADD = "emutils.ui.add";
    public static final String UI_DELETE = "emutils.ui.delete";
    public static final String UI_CLEAR_ALL = "emutils.ui.clear_all";
    public static final String UI_BLOCKS = "emutils.ui.blocks";
    public static final String UI_ADD_WAYPOINT = "emutils.ui.waypoint.add";
    public static final String UI_WAYPOINT_COUNT = "emutils.ui.waypoint.count";
    public static final String UI_WAYPOINT_COUNT_ONE = "emutils.ui.waypoint.count_one";
    public static final String UI_WAYPOINT_NAME = "emutils.ui.waypoint.name";
    public static final String UI_WAYPOINT_POSITION = "emutils.ui.waypoint.position";
    public static final String UI_WAYPOINT_COLOR = "emutils.ui.waypoint.color";
    public static final String UI_WAYPOINT_BEACON = "emutils.ui.waypoint.beacon";
    public static final String UI_WAYPOINT_BEACON_DESC = "emutils.ui.waypoint.beacon.desc";
    public static final String UI_USE_MY_POSITION = "emutils.ui.waypoint.use_my_position";
    public static final String UI_WAYPOINT_NEEDS_WORLD = "emutils.ui.waypoint.needs_world";
    public static final String UI_WAYPOINT_NO_WORLD_TITLE = "emutils.ui.waypoint.no_world_title";
    public static final String UI_WAYPOINT_NO_WORLD = "emutils.ui.waypoint.no_world";
    public static final String UI_WAYPOINT_TURNED_OFF = "emutils.ui.waypoint.turned_off";
    public static final String UI_WAYPOINT_SAVE_FAILED = "emutils.ui.waypoint.save_failed";
    public static final String SCREEN_EDIT_WAYPOINT =
        "emutils.screen.edit_waypoint";
    public static final String UI_WAYPOINT_EDIT = "emutils.ui.waypoint.edit";
    public static final String UI_WAYPOINT_SAVE = "emutils.ui.waypoint.save";
    public static final String UI_COPY_COORDINATES = "emutils.ui.waypoint.copy_coordinates";
    public static final String UI_BEACON_TURN_ON = "emutils.ui.waypoint.beacon_turn_on";
    public static final String UI_BEACON_TURN_OFF = "emutils.ui.waypoint.beacon_turn_off";
    public static final String UI_CLEAR_WAYPOINTS_TITLE = "emutils.ui.waypoint.clear_title";
    public static final String UI_CLEAR_WAYPOINTS_MESSAGE = "emutils.ui.waypoint.clear_message";
    public static final String UI_CLEAR_WAYPOINTS_MESSAGE_ONE = "emutils.ui.waypoint.clear_message_one";
    public static final String UI_WAYPOINT_SEARCH = "emutils.ui.waypoint.search";
    public static final String SUFFIX_COUNT = "emutils.suffix.count";
    public static final String WAYPOINT_REACHED_REMOVED = "emutils.waypoint.reached_removed";
    public static final String WAYPOINT_REACH_REMOVE = "emutils.waypoint.reach.remove";
    public static final String WAYPOINT_REACH_ASK = "emutils.waypoint.reach.ask";
    public static final String WAYPOINT_REACH_KEEP = "emutils.waypoint.reach.keep";
    public static final String OPTION_WAYPOINT_REACH_ACTION = "emutils.option.waypoint_reach_action";
    public static final String OPTION_DEATH_WAYPOINT_KEEP = "emutils.option.death_waypoint_keep";
    public static final String UI_WAYPOINT_SHARE = "emutils.ui.waypoint.share";
    public static final String WAYPOINT_SHARED = "emutils.waypoint.shared";
    public static final String WAYPOINT_SHARED_PROMPT = "emutils.waypoint.shared_prompt";
    public static final String WAYPOINT_SHARED_ADDED = "emutils.waypoint.shared_added";
    public static final String WAYPOINT_SHARED_SOMEONE = "emutils.waypoint.shared_someone";
    public static final String WAYPOINT_SHARED_EXPIRED = "emutils.waypoint.shared_expired";
    public static final String WAYPOINT_ACTION_ADD_SHARED = "emutils.waypoint.action.add_shared";
    public static final String WAYPOINT_HOVER_ADD_SHARED = "emutils.waypoint.hover.add_shared";
    public static final String WAYPOINT_NO_TARGET = "emutils.waypoint.no_target";
    public static final String WAYPOINT_SHARE_FORMAT_PLAIN = "emutils.waypoint.share_format.plain";
    public static final String WAYPOINT_SHARE_FORMAT_XAERO = "emutils.waypoint.share_format.xaero";
    public static final String WAYPOINT_SHARE_FORMAT_JOURNEYMAP = "emutils.waypoint.share_format.journeymap";
    public static final String OPTION_WAYPOINT_CHAT_PROMPT = "emutils.option.waypoint_chat_prompt";
    public static final String OPTION_WAYPOINT_CHAT_AUTO_CREATE = "emutils.option.waypoint_chat_auto_create";
    public static final String OPTION_WAYPOINT_SHARE_FORMAT = "emutils.option.waypoint_share_format";
    public static final String UI_WAYPOINT_NO_MATCH = "emutils.ui.waypoint.no_match";
    public static final String UI_WAYPOINT_SORT = "emutils.ui.waypoint.sort";
    public static final String UI_WAYPOINT_OTHER_DIMENSIONS = "emutils.ui.waypoint.other_dimensions";
    public static final String UI_WAYPOINT_OTHER_DIMENSIONS_DESC = "emutils.ui.waypoint.other_dimensions.desc";
    public static final String UI_WAYPOINT_FROM = "emutils.ui.waypoint.from";
    public static final String UI_WAYPOINT_SET = "emutils.ui.waypoint.set";
    public static final String UI_WAYPOINT_SET_PLACEHOLDER = "emutils.ui.waypoint.set_placeholder";
    public static final String UI_WAYPOINT_SET_PICK = "emutils.ui.waypoint.set_pick";
    public static final String UI_WAYPOINT_UNGROUPED = "emutils.ui.waypoint.ungrouped";
    public static final String UI_WAYPOINT_COORDS_IN = "emutils.ui.waypoint.coords_in";
    public static final String OPTION_WAYPOINT_SHOW_OTHER_DIMENSIONS = "emutils.option.waypoint_show_other_dimensions";
    public static final String HUB_ACTION_UNAVAILABLE =
        "emutils.hub.action.unavailable";
    public static final String HUB_OPEN_PACK_MANAGER =
        "emutils.hub.open_pack_manager";
    public static final String HUB_OPEN_SCRIPT_MANAGER =
        "emutils.hub.open_script_manager";
    public static final String HUB_OPEN_COMMAND_SHORTCUTS =
        "emutils.hub.open_command_shortcuts";
    public static final String HUB_SEARCH_PLACEHOLDER =
        "emutils.hub.search_placeholder";
    public static final String HUB_GROUP_RENDER = "emutils.hub.group.render";
    public static final String HUB_GROUP_HUD = "emutils.hub.group.hud";
    public static final String HUB_GROUP_UTILITY = "emutils.hub.group.utility";
    public static final String HUB_GROUP_MANAGEMENT =
        "emutils.hub.group.management";
    public static final String HUB_GROUP_QOL = "emutils.hub.group.qol";
    public static final String HUB_FEATURE_CHAT_DESC =
        "emutils.hub.feature.chat.desc";
    public static final String HUB_FEATURE_WAYPOINTS_DESC =
        "emutils.hub.feature.waypoints.desc";
    public static final String HUB_FEATURE_CURRENT_WAYPOINTS_DESC =
        "emutils.hub.feature.current_waypoints.desc";
    public static final String HUB_FEATURE_AUTO_RECONNECT_DESC =
        "emutils.hub.feature.auto_reconnect.desc";
    public static final String HUB_FEATURE_SCREENSHOT_DESC =
        "emutils.hub.feature.screenshot.desc";
    public static final String HUB_FEATURE_SCREENSHOT_GALLERY_DESC =
        "emutils.hub.feature.screenshot_gallery.desc";
    public static final String HUB_FEATURE_PACK_MANAGER_DESC =
        "emutils.hub.feature.pack_manager.desc";
    public static final String HUB_FEATURE_SCRIPT_MANAGER_DESC =
        "emutils.hub.feature.script_manager.desc";
    public static final String HUB_FEATURE_COMMAND_SHORTCUTS_DESC =
        "emutils.hub.feature.command_shortcuts.desc";
    public static final String HUB_FEATURE_HUD_DESC =
        "emutils.hub.feature.hud.desc";
    public static final String HUB_FEATURE_FOOD_HUD_DESC =
        "emutils.hub.feature.food_hud.desc";
    public static final String HUB_FEATURE_ZOOM_DESC =
        "emutils.hub.feature.zoom.desc";
    public static final String HUB_FEATURE_CAPES_DESC =
        "emutils.hub.feature.capes.desc";
    public static final String HUB_FEATURE_SPOTIFY_DESC =
        "emutils.hub.feature.spotify.desc";
    public static final String HUB_FEATURE_INVENTORY_DESC =
        "emutils.hub.feature.inventory.desc";
    public static final String HUB_FEATURE_FULLBRIGHT_DESC =
        "emutils.hub.feature.fullbright.desc";
    public static final String HUB_FEATURE_CLEAR_WEATHER_DESC =
        "emutils.hub.feature.clear_weather.desc";
    public static final String HUB_FEATURE_NO_FIRE_OVERLAY_DESC =
        "emutils.hub.feature.no_fire_overlay.desc";
    public static final String HUB_FEATURE_LOW_FIRE_OVERLAY_DESC =
        "emutils.hub.feature.low_fire_overlay.desc";
    public static final String HUB_FEATURE_LOW_SHIELD_DESC =
        "emutils.hub.feature.low_shield.desc";
    public static final String HUB_FEATURE_LOW_TOTEM_DESC =
        "emutils.hub.feature.low_totem.desc";
    public static final String HUB_FEATURE_SMALL_TOTEM_DESC =
        "emutils.hub.feature.small_totem.desc";
    public static final String HUB_FEATURE_NO_NAUSEA_DESC =
        "emutils.hub.feature.no_nausea.desc";
    public static final String HUB_FEATURE_NO_SPYGLASS_OVERLAY_DESC =
        "emutils.hub.feature.no_spyglass_overlay.desc";
    public static final String HUB_FEATURE_NO_PUMPKIN_OVERLAY_DESC =
        "emutils.hub.feature.no_pumpkin_overlay.desc";
    public static final String HUB_FEATURE_FAST_PLACE_DESC =
        "emutils.hub.feature.fast_place.desc";
    public static final String HUB_FEATURE_FAST_USE_DESC =
        "emutils.hub.feature.fast_use.desc";
    public static final String HUB_FEATURE_ANTI_DURABILITY_BREAK_DESC =
        "emutils.hub.feature.anti_durability_break.desc";
    public static final String HUB_FEATURE_AUTO_TOOL_DESC =
        "emutils.hub.feature.auto_tool.desc";
    public static final String HUB_FEATURE_AUTO_FLIGHT_DESC =
        "emutils.hub.feature.auto_flight.desc";
    public static final String HUB_FEATURE_SAFE_WALK_DESC =
        "emutils.hub.feature.safe_walk.desc";
    public static final String HUB_FEATURE_PLACE_BELOW_DESC =
        "emutils.hub.feature.place_below.desc";
    public static final String HUB_FEATURE_LOCKED_Y_PLACEMENT_DESC =
        "emutils.hub.feature.locked_y_placement.desc";
    public static final String HUB_FEATURE_FREE_CAMERA_DESC =
        "emutils.hub.feature.free_camera.desc";
    public static final String HUB_FEATURE_NO_FOG_DESC =
        "emutils.hub.feature.no_fog.desc";
    public static final String HUB_FEATURE_FOOD_HUD_APPLESKIN_DESC =
        "emutils.hub.feature.food_hud.appleskin_desc";
    public static final String UI_HANDLED_BY =
        "emutils.ui.handled_by";
    public static final String HUB_FEATURE_NO_FOG_SHADERS_DESC =
        "emutils.hub.feature.no_fog.shaders_desc";
    public static final String HUB_FEATURE_CLEAR_UNDERWATER_DESC =
        "emutils.hub.feature.clear_underwater.desc";
    public static final String HUB_FEATURE_CLEAR_LAVA_DESC =
        "emutils.hub.feature.clear_lava.desc";
    public static final String HUB_FEATURE_NO_ENVIRONMENT_FOG_DESC =
        "emutils.hub.feature.no_environment_fog.desc";
    public static final String HUB_FEATURE_NO_NETHER_PARTICLES_DESC =
        "emutils.hub.feature.no_nether_particles.desc";
    public static final String HUB_FEATURE_NO_FALLING_LEAF_PARTICLES_DESC =
        "emutils.hub.feature.no_falling_leaf_particles.desc";
    public static final String HUB_FEATURE_NO_HURT_CAM_DESC =
        "emutils.hub.feature.no_hurt_cam.desc";
    public static final String HUB_FEATURE_FREELOOK_DESC =
        "emutils.hub.feature.freelook.desc";
    public static final String HUB_FEATURE_BEACON_RADIUS_DESC =
        "emutils.hub.feature.beacon_radius.desc";
    public static final String HUB_FEATURE_LIGHT_LEVEL_OVERLAY_DESC =
        "emutils.hub.feature.light_level_overlay.desc";
    public static final String HUB_FEATURE_OWN_NAMETAG_DESC =
        "emutils.hub.feature.own_nametag.desc";
    public static final String HUB_FEATURE_SHULKER_PREVIEW_DESC =
        "emutils.hub.feature.shulker_preview.desc";
    public static final String HUB_FEATURE_BUNDLE_PREVIEW_DESC =
        "emutils.hub.feature.bundle_preview.desc";

    public static final String OPTION_ON = "emutils.option.on";
    public static final String OPTION_OFF = "emutils.option.off";
    public static final String OPTION_TOGGLE = "emutils.option.toggle";
    public static final String OPTION_LIGHT_LEVEL_OVERLAY =
        "emutils.option.light_level_overlay";
    public static final String OPTION_RESET_DEFAULTS =
        "emutils.option.reset_defaults";

    public static final String HUB_TITLE = "emutils.hub.title";
    public static final String HUB_DEATH_WAYPOINTS =
        "emutils.hub.death_waypoints";
    public static final String HUB_AUTO_RECONNECT =
        "emutils.hub.auto_reconnect";
    public static final String HUB_SCREENSHOT_HELPER =
        "emutils.hub.screenshot_helper";
    public static final String HUB_COPY_CHAT = "emutils.hub.copy_chat";
    public static final String HUB_CHAT_FEATURES = "emutils.hub.chat_features";
    public static final String HUB_HUD_OVERLAY = "emutils.hub.hud_overlay";
    public static final String HUB_FOOD_HUD = "emutils.hub.food_hud";
    public static final String HUB_ZOOM = "emutils.hub.zoom";
    public static final String HUB_TWEAKS = "emutils.hub.tweaks";
    public static final String HUB_CAPES = "emutils.hub.capes";
    public static final String HUB_SPOTIFY_PLAYER =
        "emutils.hub.spotify_player";
    public static final String HUB_INVENTORY_TOOLS =
        "emutils.hub.inventory_tools";
    public static final String SCREEN_DEATH_WAYPOINTS =
        "emutils.screen.death_waypoints";
    public static final String SCREEN_AUTO_RECONNECT =
        "emutils.screen.auto_reconnect";
    public static final String SCREEN_SCREENSHOT_HELPER =
        "emutils.screen.screenshot_helper";
    public static final String SCREEN_COPY_CHAT = "emutils.screen.copy_chat";
    public static final String SCREEN_CHAT_FEATURES =
        "emutils.screen.chat_features";
    public static final String SCREEN_CURRENT_WAYPOINTS =
        "emutils.screen.current_waypoints";
    public static final String SCREEN_SCREENSHOT_GALLERY =
        "emutils.screen.screenshot_gallery";
    public static final String SCREEN_HUD_OVERLAY =
        "emutils.screen.hud_overlay";
    public static final String SCREEN_PACK_MANAGER =
        "emutils.screen.pack_manager";
    public static final String SCREEN_SPOTIFY_PLAYER =
        "emutils.screen.spotify_player";
    public static final String SCREEN_INVENTORY_TOOLS =
        "emutils.screen.inventory_tools";
    public static final String SCREEN_SETTINGS_CHOOSER =
        "emutils.screen.settings_chooser";
    public static final String SETTINGS_CHOOSER_EMUTILS =
        "emutils.settings_chooser.emutils";
    public static final String SCREEN_SCRIPT_MANAGER =
        "emutils.screen.script_manager";
    public static final String SCREEN_COMMAND_SHORTCUTS =
        "emutils.screen.command_shortcuts";
    public static final String SCREEN_ADD_COMMAND_SHORTCUT =
        "emutils.screen.add_command_shortcut";
    public static final String SCREEN_EDIT_COMMAND_SHORTCUT =
        "emutils.screen.edit_command_shortcut";

    public static final String OPTION_AUTO_RECONNECT =
        "emutils.option.auto_reconnect";
    public static final String OPTION_AUTO_RECONNECT_MAX_TRIES =
        "emutils.option.auto_reconnect_max_tries";
    public static final String OPTION_AUTO_RECONNECT_UNLIMITED =
        "emutils.option.auto_reconnect_unlimited";
    public static final String OPTION_SCREENSHOT_HELPER =
        "emutils.option.screenshot_helper";
    public static final String OPTION_SCREENSHOT_AUTO_COPY =
        "emutils.option.screenshot_auto_copy";
    public static final String OPTION_SCREENSHOT_METADATA =
        "emutils.option.screenshot_metadata";
    public static final String OPTION_SCREENSHOT_GALLERY =
        "emutils.option.screenshot_gallery";
    public static final String OPTION_SCREENSHOT_SORT =
        "emutils.option.screenshot_sort";
    public static final String OPTION_SCREENSHOT_DELETE_CONFIRMATION =
        "emutils.option.screenshot_delete_confirmation";
    public static final String OPTION_SCREENSHOT_MAX_COUNT =
        "emutils.option.screenshot_max_count";
    public static final String OPTION_COPY_CHAT = "emutils.option.copy_chat";
    public static final String OPTION_COPY_CHAT_FORMATTING =
        "emutils.option.copy_chat_formatting";
    public static final String OPTION_COPY_CHAT_FEEDBACK =
        "emutils.option.copy_chat_feedback";
    public static final String OPTION_CHAT_TIMESTAMPS =
        "emutils.option.chat_timestamps";
    public static final String OPTION_CHAT_TIMESTAMP_24_HOUR =
        "emutils.option.chat_timestamp_24_hour";
    public static final String OPTION_SMART_CHAT_FILTERS =
        "emutils.option.smart_chat_filters";
    public static final String OPTION_DUPLICATE_MESSAGE_TIME_WINDOW =
        "emutils.option.duplicate_message_time_window";
    public static final String OPTION_CHAT_HISTORY_LENGTH =
        "emutils.option.chat_history_length";
    public static final String OPTION_KEEP_CHAT_ACROSS_SERVERS =
        "emutils.option.keep_chat_across_servers";
    public static final String OPTION_CHAT_SEARCH =
        "emutils.option.chat_search";
    public static final String CHAT_SEARCH_HINT =
        "emutils.chat.search.hint";
    public static final String CHAT_SEARCH_TOOLTIP =
        "emutils.chat.search.tooltip";
    public static final String CHAT_SEARCH_NO_MATCHES =
        "emutils.chat.search.no_matches";
    public static final String CHAT_SEARCH_MATCH =
        "emutils.chat.search.match";
    public static final String CHAT_SEARCH_MATCHES =
        "emutils.chat.search.matches";
    public static final String CHAT_JOINED =
        "emutils.chat.joined";
    public static final String OPTION_DUPLICATE_MESSAGE_WINDOW =
        "emutils.option.duplicate_message_window";
    public static final String OPTION_CHAT_MENTION_ALERTS =
        "emutils.option.chat_mention_alerts";
    public static final String OPTION_CHAT_MENTION_HIGHLIGHT =
        "emutils.option.chat_mention_highlight";
    public static final String OPTION_CHAT_MENTION_HIGHLIGHT_COLOR =
        "emutils.option.chat_mention_highlight_color";
    public static final String OPTION_CHAT_MENTION_HIGHLIGHT_STYLE =
        "emutils.option.chat_mention_highlight_style";
    public static final String OPTION_CHAT_MENTION_ALERT_VOLUME =
        "emutils.option.chat_mention_alert_volume";
    public static final String OPTION_CHAT_MENTION_ALERT_SOUND =
        "emutils.option.chat_mention_alert_sound";
    public static final String OPTION_COMMAND_SHORTCUTS =
        "emutils.option.command_shortcuts";
    public static final String OPTION_MANAGE_COMMAND_SHORTCUTS =
        "emutils.option.manage_command_shortcuts";
    public static final String OPTION_ADD_COMMAND_SHORTCUT =
        "emutils.option.add_command_shortcut";
    public static final String OPTION_CLEAR_COMMAND_SHORTCUTS =
        "emutils.option.clear_command_shortcuts";
    public static final String OPTION_DEATH_WAYPOINT =
        "emutils.option.death_waypoint";
    public static final String OPTION_DEATH_WAYPOINT_AUTO_COPY =
        "emutils.option.death_waypoint_auto_copy";
    public static final String OPTION_DEATH_COORD_FORMAT =
        "emutils.option.death_coord_format";
    public static final String OPTION_CURRENT_WAYPOINTS =
        "emutils.option.current_waypoints";
    public static final String OPTION_RETRY_DELAY =
        "emutils.option.retry_delay";
    public static final String OPTION_WAYPOINT_OPACITY =
        "emutils.option.waypoint_opacity";
    public static final String OPTION_WAYPOINT_SIZE =
        "emutils.option.waypoint_size";
    public static final String UI_WAYPOINTS_SECTION_GENERAL =
        "emutils.ui.waypoints.section.general";
    public static final String UI_WAYPOINTS_SECTION_APPEARANCE =
        "emutils.ui.waypoints.section.appearance";
    public static final String UI_WAYPOINTS_SECTION_DISPLAY =
        "emutils.ui.waypoints.section.display";
    public static final String OPTION_WAYPOINT_FONT =
        "emutils.option.waypoint_font";
    public static final String OPTION_WAYPOINT_LABEL_BACKGROUND =
        "emutils.option.waypoint_label_background";
    public static final String OPTION_WAYPOINT_EDGE_PIN =
        "emutils.option.waypoint_edge_pin";
    public static final String OPTION_WAYPOINT_XAERO =
        "emutils.option.waypoint_xaero";
    public static final String OPTION_WAYPOINT_MAX_DISTANCE =
        "emutils.option.waypoint_max_distance";
    public static final String OPTION_WAYPOINT_MAX_DISTANCE_UNLIMITED =
        "emutils.option.waypoint_max_distance.unlimited";
    public static final String OPTION_CLEAR_WAYPOINTS =
        "emutils.option.clear_waypoints";
    public static final String OPTION_HUD_OVERLAY =
        "emutils.option.hud_overlay";
    public static final String OPTION_HUD_POSITION =
        "emutils.option.hud_position";
    public static final String OPTION_HUD_SHOW_ICONS =
        "emutils.option.hud_show_icons";
    public static final String OPTION_HUD_BACKGROUND_OPACITY =
        "emutils.option.hud_background_opacity";
    public static final String OPTION_HUD_SCALE = "emutils.option.hud_scale";
    public static final String OPTION_HUD_HIDE_WITH_DEBUG =
        "emutils.option.hud_hide_with_debug";
    public static final String OPTION_HUD_LAYOUT_MODE =
        "emutils.option.hud_layout_mode";
    public static final String OPTION_HUD_LAYOUT_EDITOR =
        "emutils.option.hud_layout_editor";
    public static final String SCREEN_HUD_LAYOUT_EDITOR =
        "emutils.screen.hud_layout_editor";
    public static final String HUD_LAYOUT_EDITOR_HINT =
        "emutils.hud.layout_editor.hint";
    public static final String HUD_LAYOUT_EDITOR_SAVE =
        "emutils.hud.layout_editor.save";
    public static final String HUD_LAYOUT_EDITOR_CANCEL =
        "emutils.hud.layout_editor.cancel";
    public static final String HUD_LAYOUT_EDITOR_RESET_ALL =
        "emutils.hud.layout_editor.reset_all";
    public static final String HUD_LAYOUT_MODE_ANCHOR =
        "emutils.hud.layout_mode.anchor";
    public static final String HUD_LAYOUT_MODE_CUSTOM =
        "emutils.hud.layout_mode.custom";
    public static final String HUD_ELEMENT_INFO_OVERLAY =
        "emutils.hud.element.info_overlay";
    public static final String HUD_ELEMENT_SPOTIFY =
        "emutils.hud.element.spotify";
    public static final String HUD_ELEMENT_INVENTORY_PREVIEW =
        "emutils.hud.element.inventory_preview";
    public static final String OPTION_HUD_COORDINATES =
        "emutils.option.hud_coordinates";
    public static final String OPTION_HUD_NETHER_COORDINATES =
        "emutils.option.hud_nether_coordinates";
    public static final String OPTION_HUD_CHUNK_REGION =
        "emutils.option.hud_chunk_region";
    public static final String OPTION_HUD_BIOME = "emutils.option.hud_biome";
    public static final String OPTION_HUD_PING = "emutils.option.hud_ping";
    public static final String OPTION_HUD_FPS = "emutils.option.hud_fps";
    public static final String OPTION_HUD_FACING = "emutils.option.hud_facing";
    public static final String OPTION_HUD_SPEED = "emutils.option.hud_speed";
    public static final String OPTION_HUD_MEMORY = "emutils.option.hud_memory";
    public static final String OPTION_HUD_SERVER_TIME =
        "emutils.option.hud_server_time";
    public static final String OPTION_HUD_REAL_TIME =
        "emutils.option.hud_real_time";
    public static final String OPTION_FOOD_HUD = "emutils.option.food_hud";
    public static final String OPTION_FOOD_HUD_SATURATION_OVERLAY =
        "emutils.option.food_hud_saturation_overlay";
    public static final String OPTION_FOOD_HUD_HELD_FOOD_OVERLAY =
        "emutils.option.food_hud_held_food_overlay";
    public static final String OPTION_FOOD_HUD_OFFHAND_OVERLAY =
        "emutils.option.food_hud_offhand_overlay";
    public static final String OPTION_FOOD_HUD_EXHAUSTION_UNDERLAY =
        "emutils.option.food_hud_exhaustion_underlay";
    public static final String OPTION_FOOD_HUD_TOOLTIPS =
        "emutils.option.food_hud_tooltips";
    public static final String OPTION_FOOD_HUD_TOOLTIP_ALWAYS =
        "emutils.option.food_hud_tooltip_always";
    public static final String OPTION_FOOD_HUD_VANILLA_ANIMATIONS =
        "emutils.option.food_hud_vanilla_animations";
    public static final String OPTION_ZOOM = "emutils.option.zoom";
    public static final String OPTION_ZOOM_AMOUNT =
        "emutils.option.zoom_amount";
    public static final String OPTION_ZOOM_SCALE_SENSITIVITY =
        "emutils.option.zoom_scale_sensitivity";
    public static final String OPTION_ZOOM_CINEMATIC_CAMERA =
        "emutils.option.zoom_cinematic_camera";
    public static final String OPTION_ZOOM_HIDE_HAND =
        "emutils.option.zoom_hide_hand";
    public static final String OPTION_ZOOM_SMOOTH_TRANSITION =
        "emutils.option.zoom_smooth_transition";
    public static final String OPTION_ZOOM_TRANSITION_SPEED =
        "emutils.option.zoom_transition_speed";
    public static final String OPTION_ZOOM_HIDE_HUD =
        "emutils.option.zoom_hide_hud";
    public static final String OPTION_ZOOM_OUT_SPEED =
        "emutils.option.zoom_out_speed";
    public static final String OPTION_TWEAK_FULLBRIGHT =
        "emutils.option.tweak_fullbright";
    public static final String OPTION_TWEAK_FULLBRIGHT_STRENGTH =
        "emutils.option.tweak_fullbright_strength";
    public static final String OPTION_TWEAK_NO_FOG =
        "emutils.option.tweak_no_fog";
    public static final String OPTION_TWEAK_CLEAR_UNDERWATER =
        "emutils.option.tweak_clear_underwater";
    public static final String OPTION_TWEAK_CLEAR_LAVA =
        "emutils.option.tweak_clear_lava";
    public static final String OPTION_TWEAK_NO_ENVIRONMENT_FOG =
        "emutils.option.tweak_no_environment_fog";
    public static final String OPTION_TWEAK_NO_NETHER_PARTICLES =
        "emutils.option.tweak_no_nether_particles";
    public static final String OPTION_TWEAK_NO_FALLING_LEAF_PARTICLES =
        "emutils.option.tweak_no_falling_leaf_particles";
    public static final String OPTION_TWEAK_NO_HURT_CAM =
        "emutils.option.tweak_no_hurt_cam";
    public static final String OPTION_TWEAK_FREELOOK =
        "emutils.option.tweak_freelook";
    public static final String OPTION_FREELOOK_KEEP_PERSPECTIVE = "emutils.option.freelook_keep_perspective";
    public static final String OPTION_BEACON_RADIUS_OUTLINE =
        "emutils.option.beacon_radius_outline";
    public static final String OPTION_TWEAK_SHULKER_TOOLTIP_PREVIEW =
        "emutils.option.tweak_shulker_tooltip_preview";
    public static final String OPTION_SHULKER_PREVIEW_COLORED = "emutils.option.shulker_preview_colored";
    public static final String OPTION_TWEAK_BUNDLE_TOOLTIP_PREVIEW =
        "emutils.option.tweak_bundle_tooltip_preview";
    public static final String OPTION_TWEAK_CLEAR_WEATHER =
        "emutils.option.tweak_clear_weather";
    public static final String OPTION_TWEAK_CLEAR_WEATHER_HIDE_RAIN =
        "emutils.option.tweak_clear_weather_hide_rain";
    public static final String OPTION_TWEAK_CLEAR_WEATHER_HIDE_SNOW =
        "emutils.option.tweak_clear_weather_hide_snow";
    public static final String OPTION_TWEAK_CLEAR_WEATHER_HIDE_RAIN_EFFECTS =
        "emutils.option.tweak_clear_weather_hide_rain_effects";
    public static final String OPTION_TWEAK_CLEAR_WEATHER_HIDE_THUNDER_FLASH =
        "emutils.option.tweak_clear_weather_hide_thunder_flash";
    public static final String OPTION_TWEAK_CLEAR_WEATHER_HIDE_LIGHTNING_BOLTS =
        "emutils.option.tweak_clear_weather_hide_lightning_bolts";
    public static final String OPTION_TWEAK_NO_FIRE_OVERLAY =
        "emutils.option.tweak_no_fire_overlay";
    public static final String OPTION_TWEAK_LOW_FIRE_OVERLAY =
        "emutils.option.tweak_low_fire_overlay";
    public static final String OPTION_TWEAK_LOW_SHIELD =
        "emutils.option.tweak_low_shield";
    public static final String OPTION_TWEAK_LOW_SHIELD_AMOUNT =
        "emutils.option.tweak_low_shield_amount";
    public static final String OPTION_TWEAK_LOW_TOTEM =
        "emutils.option.tweak_low_totem";
    public static final String OPTION_TWEAK_LOW_TOTEM_AMOUNT =
        "emutils.option.tweak_low_totem_amount";
    public static final String OPTION_TWEAK_SMALL_TOTEM =
        "emutils.option.tweak_small_totem";
    public static final String OPTION_TWEAK_SMALL_TOTEM_SIZE =
        "emutils.option.tweak_small_totem_size";
    public static final String OPTION_TWEAK_NO_NAUSEA =
        "emutils.option.tweak_no_nausea";
    public static final String OPTION_TWEAK_NO_SPYGLASS_OVERLAY =
        "emutils.option.tweak_no_spyglass_overlay";
    public static final String OPTION_TWEAK_HIDE_EFFECTS = "emutils.option.tweak_hide_effects";
    public static final String OPTION_TWEAK_HIDE_EFFECTS_HUD = "emutils.option.tweak_hide_effects_hud";
    public static final String OPTION_TWEAK_HIDE_EFFECTS_INVENTORY = "emutils.option.tweak_hide_effects_inventory";
    public static final String HUB_FEATURE_HIDE_EFFECTS_DESC = "emutils.hub.feature.hide_effects.desc";
    public static final String OPTION_TWEAK_NO_PUMPKIN_OVERLAY =
        "emutils.option.tweak_no_pumpkin_overlay";
    public static final String OPTION_TWEAK_FAST_PLACE =
        "emutils.option.tweak_fast_place";
    public static final String OPTION_TWEAK_FAST_USE =
        "emutils.option.tweak_fast_use";
    public static final String OPTION_TWEAK_ANTI_DURABILITY_BREAK =
        "emutils.option.tweak_anti_durability_break";
    public static final String OPTION_AUTO_TOOL =
        "emutils.option.auto_tool";
    public static final String OPTION_AUTO_TOOL_MODE =
        "emutils.option.auto_tool_mode";
    public static final String OPTION_AUTO_TOOL_MODE_LEGIT =
        "emutils.option.auto_tool_mode.legit";
    public static final String OPTION_AUTO_TOOL_MODE_UNFAIR =
        "emutils.option.auto_tool_mode.unfair";
    public static final String OPTION_AUTO_TOOL_RETURN_TO_PREVIOUS_ITEM =
        "emutils.option.auto_tool_return_to_previous_item";
    public static final String OPTION_TWEAK_SAFE_WALK =
        "emutils.option.tweak_safe_walk";
    public static final String OPTION_TWEAK_PLACE_BELOW =
        "emutils.option.tweak_place_below";
    public static final String OPTION_TWEAK_LOCKED_Y_PLACEMENT =
        "emutils.option.tweak_locked_y_placement";
    public static final String OPTION_TWEAK_FREE_CAMERA =
        "emutils.option.tweak_free_camera";
    public static final String OPTION_FREE_CAMERA_HUD_MODE =
        "emutils.option.free_camera_hud_mode";
    public static final String OPTION_FREE_CAMERA_HUD_MODE_SPECTATOR =
        "emutils.option.free_camera_hud_mode.spectator";
    public static final String OPTION_FREE_CAMERA_HUD_MODE_REGULAR =
        "emutils.option.free_camera_hud_mode.regular";
    public static final String OPTION_FREE_CAMERA_BOOST_MULTIPLIER =
        "emutils.option.free_camera_boost_multiplier";
    public static final String OPTION_FREE_CAMERA_HORIZONTAL_SPEED =
        "emutils.option.free_camera_horizontal_speed";
    public static final String OPTION_FREE_CAMERA_VERTICAL_SPEED =
        "emutils.option.free_camera_vertical_speed";
    public static final String OPTION_FREE_CAMERA_COLLISION =
        "emutils.option.free_camera_collision";
    public static final String OPTION_FREE_CAMERA_DOUBLE_TAP =
        "emutils.option.free_camera_double_tap";
    public static final String OPTION_FREE_CAMERA_CUSTOM_FOV =
        "emutils.option.free_camera_custom_fov";
    public static final String OPTION_FREE_CAMERA_FOV =
        "emutils.option.free_camera_fov";
    public static final String OPTION_AUTO_FLIGHT_GEAR =
        "emutils.option.auto_flight_gear";
    public static final String OPTION_TWEAK_AUTO_SWITCH_ELYTRA =
        "emutils.option.tweak_auto_switch_elytra";
    public static final String OPTION_TWEAK_AUTO_SWITCH_ROCKETS =
        "emutils.option.tweak_auto_switch_rockets";
    public static final String OPTION_AUTO_SWITCH_ROCKETS_HOTBAR_SLOT =
        "emutils.option.auto_switch_rockets_hotbar_slot";
    public static final String OPTION_AUTO_FLIGHT_IGNORE_SHORT_FALLS =
        "emutils.option.auto_flight_ignore_short_falls";
    public static final String OPTION_AUTO_FLIGHT_DOUBLE_JUMP =
        "emutils.option.auto_flight_double_jump";
    public static final String OPTION_TWEAK_OWN_NAMETAG =
        "emutils.option.tweak_own_nametag";
    public static final String OPTION_PACK_MANAGER =
        "emutils.option.pack_manager";
    public static final String OPTION_PACK_MANAGER_REPLACE_RESOURCE_PACKS_BUTTON =
        "emutils.option.pack_manager_replace_resource_packs_button";
    public static final String OPTION_PACK_MANAGER_SHOW_SHADERS_WITHOUT_IRIS =
        "emutils.option.pack_manager_show_shaders_without_iris";
    public static final String OPTION_PACK_MANAGER_SEARCH_LIMIT =
        "emutils.option.pack_manager_search_limit";
    public static final String OPTION_CUSTOM_CAPES =
        "emutils.option.custom_capes";
    public static final String OPTION_CAPE_MINECRAFT = "emutils.option.cape.minecraft";
    public static final String OPTION_CAPE_OPTIFINE =
        "emutils.option.cape.optifine";
    public static final String OPTION_CAPE_LABYMOD =
        "emutils.option.cape.labymod";
    public static final String OPTION_CAPE_MINECRAFTCAPES =
        "emutils.option.cape.minecraftcapes";
    public static final String OPTION_CAPE_COSMETICA =
        "emutils.option.cape.cosmetica";
    public static final String OPTION_CAPE_CLOAKSPLUS =
        "emutils.option.cape.cloaksplus";
    public static final String CAPES_HINT = "emutils.capes.hint";
    public static final String OPTION_SPOTIFY = "emutils.option.spotify";
    public static final String OPTION_CHAT_FEATURES = "emutils.option.chat_features";
    public static final String OPTION_SPOTIFY_PLAYER =
        "emutils.option.spotify_player";
    public static final String OPTION_SPOTIFY_HUD_OVERLAY =
        "emutils.option.spotify_hud_overlay";
    public static final String OPTION_SPOTIFY_PLAYER_SCROLL_TITLES =
        "emutils.option.spotify_player_scroll_titles";
    public static final String OPTION_SPOTIFY_HUD_SCROLL_TITLES =
        "emutils.option.spotify_hud_scroll_titles";
    public static final String OPTION_SPOTIFY_HUD_BACKGROUND_OPACITY =
        "emutils.option.spotify_hud_background_opacity";
    public static final String OPTION_SPOTIFY_HUD_SCALE =
        "emutils.option.spotify_hud_scale";
    public static final String OPTION_INVENTORY_TOOLS =
        "emutils.option.inventory_tools";
    public static final String OPTION_SLOT_LOCKING =
        "emutils.option.slot_locking";
    public static final String OPTION_SLOT_BINDING =
        "emutils.option.slot_binding";
    public static final String OPTION_SLOT_LOCK_STYLE = "emutils.option.slot_lock_style";
    public static final String OPTION_SLOT_LOCK_COLOR =
        "emutils.option.slot_lock_color";
    public static final String OPTION_BOUND_SLOT_COLOR =
        "emutils.option.bound_slot_color";
    public static final String OPTION_SLOT_BINDING_SHOW_ICONS =
        "emutils.option.slot_binding_show_icons";
    public static final String OPTION_SLOT_BINDING_LOCK_BOUND_SLOTS =
        "emutils.option.slot_binding_lock_bound_slots";
    public static final String OPTION_HOVER_TRANSFER =
        "emutils.option.hover_transfer";
    public static final String OPTION_HOVER_TRANSFER_GLOBAL =
        "emutils.option.hover_transfer_global";
    public static final String OPTION_SORT_BUTTONS =
        "emutils.option.sort_buttons";
    public static final String OPTION_SORT_SPEED =
        "emutils.option.sort_speed";
    public static final String OPTION_SORT_MODE = "emutils.option.sort_mode";
    public static final String OPTION_HIDE_BUTTONS_IN_MENUS = "emutils.option.hide_buttons_in_menus";
    public static final String INVENTORY_SEARCH_HINT = "emutils.inventory.search.hint";
    public static final String OPTION_INVENTORY_SEARCH = "emutils.option.inventory_search";
    public static final String OPTION_INVENTORY_SEARCH_DIM = "emutils.option.inventory_search_dim";
    public static final String OPTION_INVENTORY_SEARCH_SHULKERS = "emutils.option.inventory_search_shulkers";
    public static final String OPTION_INVENTORY_SEARCH_REMEMBER = "emutils.option.inventory_search_remember";
    public static final String OPTION_INVENTORY_SEARCH_CREATIVE = "emutils.option.inventory_search_creative";
    public static final String UI_INVENTORY_SECTION_SLOTS = "emutils.ui.inventory.section.slots";
    public static final String UI_INVENTORY_SECTION_MOVING = "emutils.ui.inventory.section.moving";
    public static final String UI_INVENTORY_SECTION_SEARCH = "emutils.ui.inventory.section.search";
    public static final String UI_INVENTORY_SECTION_MORE = "emutils.ui.inventory.section.more";
    public static final String OPTION_QUICK_STACK =
        "emutils.option.quick_stack";
    public static final String OPTION_QUICK_STACK_SPEED =
        "emutils.option.quick_stack_speed";
    public static final String OPTION_AUTO_REFILL =
        "emutils.option.auto_refill";
    public static final String OPTION_INVENTORY_PREVIEW =
        "emutils.option.inventory_preview";
    public static final String OPTION_PRESERVE_CONTAINER_CURSOR =
        "emutils.option.preserve_container_cursor";
    public static final String OPTION_INVENTORY_PREVIEW_OPACITY =
        "emutils.option.inventory_preview_opacity";
    public static final String INVENTORY_LOCK_COLOR_RED =
        "emutils.container.lock_color.red";
    public static final String INVENTORY_LOCK_COLOR_YELLOW =
        "emutils.container.lock_color.yellow";
    public static final String INVENTORY_LOCK_COLOR_GREEN =
        "emutils.container.lock_color.green";
    public static final String INVENTORY_LOCK_COLOR_BLUE =
        "emutils.container.lock_color.blue";
    public static final String INVENTORY_BOUND_COLOR_GRAY =
        "emutils.container.bound_color.gray";
    public static final String INVENTORY_BOUND_COLOR_WHITE =
        "emutils.container.bound_color.white";
    public static final String INVENTORY_BOUND_COLOR_DARK_BLUE =
        "emutils.container.bound_color.dark_blue";
    public static final String SPOTIFY_PLAYER_TITLE =
        "emutils.spotify.player.title";
    public static final String SPOTIFY_PLAYER_NO_TRACK =
        "emutils.spotify.player.no_track";
    public static final String SPOTIFY_PLAYER_UNAVAILABLE =
        "emutils.spotify.player.unavailable";
    public static final String SPOTIFY_PLAYER_HINT =
        "emutils.spotify.player.hint";
    public static final String SPOTIFY_PREVIOUS =
        "emutils.spotify.action.previous";
    public static final String SPOTIFY_PLAY_PAUSE =
        "emutils.spotify.action.play_pause";
    public static final String SPOTIFY_NEXT = "emutils.spotify.action.next";
    public static final String HUD_ANCHOR_TOP_LEFT =
        "emutils.hud.anchor.top_left";
    public static final String HUD_ANCHOR_TOP_CENTER =
        "emutils.hud.anchor.top_center";
    public static final String HUD_ANCHOR_TOP_RIGHT =
        "emutils.hud.anchor.top_right";
    public static final String HUD_ANCHOR_BOTTOM_LEFT =
        "emutils.hud.anchor.bottom_left";
    public static final String HUD_ANCHOR_BOTTOM_CENTER =
        "emutils.hud.anchor.bottom_center";
    public static final String HUD_ANCHOR_BOTTOM_RIGHT =
        "emutils.hud.anchor.bottom_right";
    public static final String HUD_COORDS = "emutils.hud.coords";
    public static final String HUD_FREE_CAMERA_COORDS =
        "emutils.hud.free_camera_coords";
    public static final String HUD_CHUNK_REGION = "emutils.hud.chunk_region";
    public static final String HUD_BIOME = "emutils.hud.biome";
    public static final String HUD_PING = "emutils.hud.ping";
    public static final String HUD_FPS = "emutils.hud.fps";
    public static final String HUD_FACING = "emutils.hud.facing";
    public static final String HUD_SPEED = "emutils.hud.speed";
    public static final String OPTION_HUD_DIMENSION = "emutils.option.hud_dimension";
    public static final String OPTION_HUD_DAY_NIGHT = "emutils.option.hud_day_night";
    public static final String OPTION_HUD_SLIME_CHUNK = "emutils.option.hud_slime_chunk";
    public static final String OPTION_HUD_TARGET_BLOCK = "emutils.option.hud_target_block";
    public static final String OPTION_HUD_TPS = "emutils.option.hud_tps";
    public static final String OPTION_HUD_TPS_COLORS = "emutils.option.hud_tps_colors";
    public static final String OPTION_HUD_TPS_COMPACT = "emutils.option.hud_tps_compact";
    public static final String OPTION_HUD_HIDE_IN_CONTAINERS = "emutils.option.hud_hide_in_containers";
    public static final String OPTION_HUD_TEXT_SHADOW = "emutils.option.hud_text_shadow";
    public static final String OPTION_HUD_TEXT_SHADOW_AUTO = "emutils.option.hud_text_shadow.auto";
    public static final String OPTION_HUD_TEXT_SHADOW_ON = "emutils.option.hud_text_shadow.on";
    public static final String OPTION_HUD_TEXT_SHADOW_OFF = "emutils.option.hud_text_shadow.off";
    public static final String HUD_DIMENSION = "emutils.hud.dimension";
    public static final String HUD_DAY_NIGHT = "emutils.hud.day_night";
    public static final String HUD_DAY_IN = "emutils.hud.day_in";
    public static final String HUD_NIGHT_IN = "emutils.hud.night_in";
    public static final String HUD_DAY_NIGHT_STOPPED = "emutils.hud.day_night_stopped";
    public static final String HUD_SLIME_CHUNK = "emutils.hud.slime_chunk";
    public static final String HUD_SLIME_CHUNK_UNKNOWN = "emutils.hud.slime_chunk_unknown";
    public static final String HUD_YES = "emutils.hud.yes";
    public static final String HUD_NO = "emutils.hud.no";
    public static final String HUD_TARGET_BLOCK = "emutils.hud.target_block";
    public static final String HUD_TPS = "emutils.hud.tps";
    public static final String UI_HUD_SECTION_GENERAL = "emutils.ui.hud.section.general";
    public static final String UI_HUD_SECTION_WORLD = "emutils.ui.hud.section.world";
    public static final String UI_HUD_SECTION_PERFORMANCE = "emutils.ui.hud.section.performance";
    public static final String UI_HUD_SECTION_TIME = "emutils.ui.hud.section.time";
    public static final String HUD_MEMORY = "emutils.hud.memory";
    public static final String HUD_SERVER_TIME = "emutils.hud.server_time";
    public static final String HUD_REAL_TIME = "emutils.hud.real_time";
    public static final String HUD_LOCKED_Y = "emutils.hud.locked_y";
    public static final String HUB_LOOK_AT_INFO = "emutils.hub.look_at_info";
    public static final String HUB_FEATURE_LOOK_AT_INFO_DESC = "emutils.hub.feature.look_at_info.desc";
    public static final String HUD_ELEMENT_LOOK_AT_INFO = "emutils.hud.element.look_at_info";
    public static final String OPTION_LOOK_AT_INFO = "emutils.option.look_at_info";
    public static final String OPTION_LOOK_AT_INFO_BLOCKS = "emutils.option.look_at_info_blocks";
    public static final String OPTION_LOOK_AT_INFO_ENTITIES = "emutils.option.look_at_info_entities";
    public static final String OPTION_LOOK_AT_INFO_SHOW_ID = "emutils.option.look_at_info_show_id";
    public static final String OPTION_LOOK_AT_INFO_POSITION = "emutils.option.look_at_info_position";
    public static final String OPTION_LOOK_AT_INFO_HARDNESS = "emutils.option.look_at_info_hardness";
    public static final String OPTION_LOOK_AT_INFO_BREAK_TIME = "emutils.option.look_at_info_break_time";
    public static final String OPTION_LOOK_AT_INFO_TOOL = "emutils.option.look_at_info_tool";
    public static final String OPTION_LOOK_AT_INFO_HARVEST = "emutils.option.look_at_info_harvest";
    public static final String OPTION_LOOK_AT_INFO_HEALTH = "emutils.option.look_at_info_health";
    public static final String OPTION_LOOK_AT_INFO_ARMOR = "emutils.option.look_at_info_armor";
    public static final String OPTION_LOOK_AT_INFO_EFFECTS = "emutils.option.look_at_info_effects";
    public static final String UI_LOOK_AT_SECTION_BLOCK = "emutils.ui.look_at.section.block";
    public static final String UI_LOOK_AT_SECTION_ENTITY = "emutils.ui.look_at.section.entity";
    public static final String HUB_ITEM_PICKUP_LOG = "emutils.hub.item_pickup_log";
    public static final String HUB_FEATURE_ITEM_PICKUP_LOG_DESC = "emutils.hub.feature.item_pickup_log.desc";
    public static final String HUD_ELEMENT_ITEM_PICKUP_LOG = "emutils.hud.element.item_pickup_log";
    public static final String OPTION_ITEM_PICKUP_LOG = "emutils.option.item_pickup_log";
    public static final String OPTION_ITEM_PICKUP_LOG_DURATION = "emutils.option.item_pickup_log_duration";
    public static final String OPTION_ITEM_PICKUP_LOG_LINES = "emutils.option.item_pickup_log_lines";
    public static final String OPTION_ITEM_PICKUP_LOG_SHOW_TOTAL = "emutils.option.item_pickup_log_show_total";
    public static final String HUB_BLOCK_OUTLINE = "emutils.hub.block_outline";
    public static final String HUB_FEATURE_BLOCK_OUTLINE_DESC = "emutils.hub.feature.block_outline.desc";
    public static final String OPTION_BLOCK_OUTLINE = "emutils.option.block_outline";
    public static final String OPTION_BLOCK_OUTLINE_COLOR = "emutils.option.block_outline_color";
    public static final String OPTION_BLOCK_OUTLINE_OPACITY = "emutils.option.block_outline_opacity";
    public static final String OPTION_BLOCK_OUTLINE_THICKNESS = "emutils.option.block_outline_thickness";
    public static final String OPTION_BLOCK_OUTLINE_FILL = "emutils.option.block_outline_fill";
    public static final String OPTION_BLOCK_OUTLINE_FILL_COLOR = "emutils.option.block_outline_fill_color";
    public static final String OPTION_BLOCK_OUTLINE_FILL_OPACITY = "emutils.option.block_outline_fill_opacity";
    public static final String HUB_ARMOR_STATUS = "emutils.hub.armor_status";
    public static final String HUB_FEATURE_ARMOR_STATUS_DESC = "emutils.hub.feature.armor_status.desc";
    public static final String HUD_ELEMENT_ARMOR_STATUS = "emutils.hud.element.armor_status";
    public static final String OPTION_ARMOR_STATUS = "emutils.option.armor_status";
    public static final String OPTION_ARMOR_STATUS_HELMET = "emutils.option.armor_status_helmet";
    public static final String OPTION_ARMOR_STATUS_CHESTPLATE = "emutils.option.armor_status_chestplate";
    public static final String OPTION_ARMOR_STATUS_LEGGINGS = "emutils.option.armor_status_leggings";
    public static final String OPTION_ARMOR_STATUS_BOOTS = "emutils.option.armor_status_boots";
    public static final String OPTION_ARMOR_STATUS_MAIN_HAND = "emutils.option.armor_status_main_hand";
    public static final String OPTION_ARMOR_STATUS_OFF_HAND = "emutils.option.armor_status_off_hand";
    public static final String OPTION_ARMOR_STATUS_FIREWORKS = "emutils.option.armor_status_fireworks";
    public static final String OPTION_ARMOR_STATUS_HIDE_IN_CONTAINERS = "emutils.option.armor_status_hide_in_containers";
    public static final String OPTION_ARMOR_STATUS_DISPLAY = "emutils.option.armor_status_display";
    public static final String OPTION_ARMOR_STATUS_DISPLAY_REMAINING = "emutils.option.armor_status_display.remaining";
    public static final String OPTION_ARMOR_STATUS_DISPLAY_REMAINING_MAX = "emutils.option.armor_status_display.remaining_max";
    public static final String OPTION_ARMOR_STATUS_DISPLAY_PERCENT = "emutils.option.armor_status_display.percent";
    public static final String OPTION_ARMOR_STATUS_BAR = "emutils.option.armor_status_bar";
    public static final String OPTION_ARMOR_STATUS_LOW_PERCENT = "emutils.option.armor_status_low_percent";
    public static final String OPTION_ARMOR_STATUS_FLASH = "emutils.option.armor_status_flash";
    public static final String OPTION_ARMOR_STATUS_SOUND = "emutils.option.armor_status_sound";
    public static final String UI_ARMOR_STATUS_SECTION_ITEMS = "emutils.ui.armor_status.section.items";
    public static final String UI_ARMOR_STATUS_SECTION_DISPLAY = "emutils.ui.armor_status.section.display";
    public static final String HUB_SCOREBOARD = "emutils.hub.scoreboard";
    public static final String HUB_FEATURE_SCOREBOARD_DESC = "emutils.hub.feature.scoreboard.desc";
    public static final String HUD_ELEMENT_SCOREBOARD = "emutils.hud.element.scoreboard";
    public static final String OPTION_SCOREBOARD = "emutils.option.scoreboard";
    public static final String OPTION_SCOREBOARD_STYLE = "emutils.option.scoreboard_style";
    public static final String OPTION_HUD_STYLE_CARD = "emutils.option.hud_style.card";
    public static final String OPTION_HUD_STYLE_VANILLA = "emutils.option.hud_style.vanilla";
    public static final String OPTION_SCOREBOARD_FONT = "emutils.option.scoreboard_font";
    public static final String OPTION_HUD_FONT_MINECRAFT = "emutils.option.hud_font.minecraft";
    public static final String OPTION_HUD_FONT_EMUTILS = "emutils.option.hud_font.emutils";
    public static final String OPTION_SCOREBOARD_SHOW_NUMBERS = "emutils.option.scoreboard_show_numbers";
    public static final String OPTION_SCOREBOARD_TITLE_ALIGNMENT = "emutils.option.scoreboard_title_alignment";
    public static final String OPTION_SCOREBOARD_TITLE_CENTERED = "emutils.option.scoreboard_title_alignment.centered";
    public static final String OPTION_SCOREBOARD_TITLE_LEFT = "emutils.option.scoreboard_title_alignment.left";
    public static final String OPTION_SCOREBOARD_TITLE_BOLD = "emutils.option.scoreboard_title_bold";
    public static final String UI_SCOREBOARD_SECTION_LOOK = "emutils.ui.scoreboard.section.look";
    public static final String UI_SCOREBOARD_SECTION_CONTENT = "emutils.ui.scoreboard.section.content";
    public static final String HUB_TAB_LIST = "emutils.hub.tab_list";
    public static final String HUB_FEATURE_TAB_LIST_DESC = "emutils.hub.feature.tab_list.desc";
    public static final String HUD_ELEMENT_TAB_LIST = "emutils.hud.element.tab_list";
    public static final String OPTION_TAB_LIST = "emutils.option.tab_list";
    public static final String OPTION_TAB_LIST_STYLE = "emutils.option.tab_list_style";
    public static final String OPTION_TAB_LIST_FONT = "emutils.option.tab_list_font";
    public static final String OPTION_TAB_LIST_HEADS = "emutils.option.tab_list_heads";
    public static final String OPTION_TAB_LIST_HIGHLIGHT_SELF = "emutils.option.tab_list_highlight_self";
    public static final String OPTION_TAB_LIST_ANIMATION = "emutils.option.tab_list_animation";
    public static final String OPTION_TAB_LIST_CENTERED = "emutils.option.tab_list_centered";
    public static final String OPTION_TAB_LIST_SORT = "emutils.option.tab_list_sort";
    public static final String OPTION_TAB_LIST_SORT_VANILLA = "emutils.option.tab_list_sort.vanilla";
    public static final String OPTION_TAB_LIST_SORT_NAME = "emutils.option.tab_list_sort.name";
    public static final String OPTION_TAB_LIST_SORT_PING = "emutils.option.tab_list_sort.ping";
    public static final String OPTION_TAB_LIST_COLUMNS = "emutils.option.tab_list_columns";
    public static final String OPTION_TAB_LIST_COLUMNS_AUTO = "emutils.option.tab_list_columns.auto";
    public static final String OPTION_TAB_LIST_ROW_HEIGHT = "emutils.option.tab_list_row_height";
    public static final String OPTION_TAB_LIST_PING = "emutils.option.tab_list_ping";
    public static final String OPTION_TAB_LIST_PING_BARS = "emutils.option.tab_list_ping.bars";
    public static final String OPTION_TAB_LIST_PING_NUMBER = "emutils.option.tab_list_ping.number";
    public static final String OPTION_TAB_LIST_PING_BOTH = "emutils.option.tab_list_ping.both";
    public static final String OPTION_TAB_LIST_PING_COLORS = "emutils.option.tab_list_ping_colors";
    public static final String UI_TAB_LIST_SECTION_LOOK = "emutils.ui.tab_list.section.look";
    public static final String UI_TAB_LIST_SECTION_PLAYERS = "emutils.ui.tab_list.section.players";
    public static final String UI_TAB_LIST_SECTION_PING = "emutils.ui.tab_list.section.ping";
    public static final String OPTION_AUTO_TOOL_FORTUNE = "emutils.option.auto_tool_fortune";
    public static final String OPTION_AUTO_TOOL_SILK_TOUCH = "emutils.option.auto_tool_silk_touch";
    public static final String OPTION_AUTO_TOOL_EFFICIENCY = "emutils.option.auto_tool_efficiency";
    public static final String UI_AUTO_TOOL_SECTION_GENERAL = "emutils.ui.auto_tool.section.general";
    public static final String UI_AUTO_TOOL_SECTION_ENCHANTMENTS = "emutils.ui.auto_tool.section.enchantments";
    public static final String UI_AUTO_TOOL_SECTION_HOTBAR = "emutils.ui.auto_tool.section.hotbar";
    /** Followed by the hotbar slot number, 1-9. */
    public static final String OPTION_AUTO_TOOL_HOTBAR_SLOT_PREFIX = "emutils.option.auto_tool_hotbar_slot_";
    public static final String HUB_KEYSTROKES = "emutils.hub.keystrokes";
    public static final String HUB_FEATURE_KEYSTROKES_DESC = "emutils.hub.feature.keystrokes.desc";
    public static final String HUD_ELEMENT_KEYSTROKES = "emutils.hud.element.keystrokes";
    public static final String OPTION_KEYSTROKES = "emutils.option.keystrokes";
    public static final String OPTION_KEYSTROKES_MOUSE = "emutils.option.keystrokes_mouse";
    public static final String OPTION_KEYSTROKES_CPS = "emutils.option.keystrokes_cps";
    public static final String OPTION_KEYSTROKES_SPACE = "emutils.option.keystrokes_space";
    public static final String OPTION_KEYSTROKES_SNEAK = "emutils.option.keystrokes_sneak";
    public static final String OPTION_KEYSTROKES_STYLE = "emutils.option.keystrokes_style";
    public static final String OPTION_KEYSTROKES_STYLE_ROUNDED = "emutils.option.keystrokes_style.rounded";
    public static final String OPTION_KEYSTROKES_STYLE_SQUARE = "emutils.option.keystrokes_style.square";
    public static final String OPTION_KEYSTROKES_MENU_ACCENT = "emutils.option.keystrokes_menu_accent";
    public static final String OPTION_KEYSTROKES_PRESSED_COLOR = "emutils.option.keystrokes_pressed_color";
    public static final String OPTION_KEYSTROKES_HIDE_IN_CONTAINERS = "emutils.option.keystrokes_hide_in_containers";
    public static final String UI_KEYSTROKES_SECTION_KEYS = "emutils.ui.keystrokes.section.keys";
    public static final String UI_KEYSTROKES_SECTION_STYLE = "emutils.ui.keystrokes.section.style";
    public static final String HUD_KEYSTROKES_LMB = "emutils.hud.keystrokes.lmb";
    public static final String HUD_KEYSTROKES_RMB = "emutils.hud.keystrokes.rmb";
    public static final String HUD_KEYSTROKES_CPS = "emutils.hud.keystrokes.cps";
    public static final String HUB_MINIMAP = "emutils.hub.minimap";
    public static final String HUB_FEATURE_MINIMAP_DESC = "emutils.hub.feature.minimap.desc";
    public static final String HUD_ELEMENT_MINIMAP = "emutils.hud.element.minimap";
    public static final String OPTION_MINIMAP = "emutils.option.minimap";
    public static final String OPTION_MINIMAP_SHAPE = "emutils.option.minimap_shape";
    public static final String OPTION_MINIMAP_SHAPE_SQUARE = "emutils.option.minimap_shape.square";
    public static final String OPTION_MINIMAP_SHAPE_ROUND = "emutils.option.minimap_shape.round";
    public static final String OPTION_MINIMAP_ROTATE = "emutils.option.minimap_rotate";
    public static final String OPTION_MINIMAP_ZOOM = "emutils.option.minimap_zoom";
    public static final String OPTION_MINIMAP_COORDINATES = "emutils.option.minimap_coordinates";
    public static final String OPTION_MINIMAP_WAYPOINTS = "emutils.option.minimap_waypoints";
    public static final String OPTION_MINIMAP_WAYPOINTS_PINNED = "emutils.option.minimap_waypoints_pinned";
    public static final String OPTION_MAP_CAVES = "emutils.option.map_caves";
    public static final String OPTION_MAP_CEILING_FULL = "emutils.option.map_ceiling_full";
    public static final String OPTION_MAP_RADAR = "emutils.option.map_radar";
    public static final String OPTION_MAP_RADAR_NAMES = "emutils.option.map_radar_names";
    public static final String HUB_ENTITY_RADAR = "emutils.hub.entity_radar";
    public static final String HUB_FEATURE_ENTITY_RADAR_DESC = "emutils.hub.feature.entity_radar.desc";
    public static final String UI_RADAR_SECTION_ENTITIES = "emutils.ui.radar.section.entities";
    public static final String UI_RADAR_SECTION_ICONS = "emutils.ui.radar.section.icons";
    public static final String UI_RADAR_SECTION_NAMES = "emutils.ui.radar.section.names";
    public static final String UI_RADAR_SECTION_COLORS = "emutils.ui.radar.section.colors";
    public static final String UI_RADAR_SECTION_DISPLAY = "emutils.ui.radar.section.display";
    public static final String OPTION_RADAR_ICON_SIZE = "emutils.option.radar_icon_size";
    public static final String OPTION_RADAR_NPC_NAMES = "emutils.option.radar_npc_names";
    public static final String OPTION_RADAR_NAME_COLORS = "emutils.option.radar_name_colors";
    public static final String OPTION_RADAR_NAME_BACKGROUND = "emutils.option.radar_name_background";
    public static final String OPTION_RADAR_HIDE_OVERLAPPING_NAMES = "emutils.option.radar_hide_overlapping_names";
    public static final String OPTION_RADAR_ON_MINIMAP = "emutils.option.radar_on_minimap";
    public static final String OPTION_RADAR_ON_WORLD_MAP = "emutils.option.radar_on_world_map";
    public static final String OPTION_RADAR_FADE = "emutils.option.radar_fade";
    public static final String OPTION_RADAR_HIDE = "emutils.option.radar_hide";
    public static final String MAP_CAVES_FORCED = "emutils.map.caves_forced";
    public static final String MAP_CAVES_AUTO = "emutils.map.caves_auto";
    public static final String UI_MINIMAP_SECTION_MAP = "emutils.ui.minimap.section.map";
    public static final String UI_MINIMAP_SECTION_SHOW = "emutils.ui.minimap.section.show";
    public static final String HUD_MINIMAP_NORTH = "emutils.hud.minimap.north";
    public static final String OPTION_WORLD_MAP = "emutils.option.world_map";
    public static final String HUB_FEATURE_WORLD_MAP_DESC = "emutils.hub.feature.world_map.desc";
    public static final String SCREEN_WORLD_MAP = "emutils.screen.world_map";
    public static final String WORLD_MAP_HINT = "emutils.world_map.hint";
    public static final String WORLD_MAP_HINT_OTHER = "emutils.world_map.hint_other";
    public static final String WORLD_MAP_OVERWORLD = "emutils.world_map.overworld";
    public static final String WORLD_MAP_NETHER = "emutils.world_map.nether";
    public static final String WORLD_MAP_END = "emutils.world_map.end";
    public static final String WORLD_MAP_ADD_WAYPOINT = "emutils.world_map.add_waypoint";
    public static final String WORLD_MAP_EDIT_WAYPOINT = "emutils.world_map.edit_waypoint";
    public static final String WORLD_MAP_TELEPORT = "emutils.world_map.teleport";
    public static final String WORLD_MAP_ADD_TEMPORARY = "emutils.world_map.add_temporary";
    public static final String WORLD_MAP_TELEPORT_COMMAND = "emutils.world_map.teleport_command";
    public static final String WORLD_MAP_TELEPORT_COMMAND_MESSAGE = "emutils.world_map.teleport_command.message";
    public static final String WORLD_MAP_TELEPORT_COMMAND_INVALID = "emutils.world_map.teleport_command.invalid";
    public static final String WORLD_MAP_TELEPORT_COMMAND_SAVE = "emutils.world_map.teleport_command.save";
    public static final String WAYPOINT_TEMPORARY_LABEL = "emutils.waypoint.temporary_label";
    public static final String WORLD_MAP_EXPORT = "emutils.world_map.export";
    public static final String WORLD_MAP_EXPORTING = "emutils.world_map.exporting";
    public static final String CHAT_MAP_EXPORTED = "emutils.chat.map_exported";
    public static final String CHAT_MAP_EXPORT_EMPTY = "emutils.chat.map_export_empty";
    public static final String CHAT_MAP_EXPORT_FAILED = "emutils.chat.map_export_failed";
    public static final String WORLD_MAP_COPY_COORDINATES = "emutils.world_map.copy_coordinates";
    public static final String WORLD_MAP_SHARE = "emutils.world_map.share";
    public static final String WORLD_MAP_TELEPORT_WAYPOINT = "emutils.world_map.teleport_waypoint";
    public static final String WORLD_MAP_HIDE_WAYPOINT = "emutils.world_map.hide_waypoint";
    public static final String WORLD_MAP_SHOW_WAYPOINT = "emutils.world_map.show_waypoint";
    public static final String WORLD_MAP_CONFIRM_DELETE = "emutils.world_map.confirm_delete";
    public static final String WORLD_MAP_SHARE_LOCATION = "emutils.world_map.share_location";
    public static final String WORLD_MAP_LOCATION = "emutils.world_map.location";
    public static final String WORLD_MAP_LOADING = "emutils.world_map.loading";
    public static final String WORLD_MAP_SURFACE = "emutils.world_map.surface";
    public static final String WORLD_MAP_UNDERGROUND = "emutils.world_map.underground";
    public static final String WORLD_MAP_FULL = "emutils.world_map.full";
    public static final String WORLD_MAP_YOUR_HEIGHT = "emutils.world_map.your_height";
    public static final String WORLD_MAP_HERE = "emutils.world_map.here";
    public static final String WORLD_MAP_RENAME_WORLD = "emutils.world_map.rename_world";
    public static final String WORLD_MAP_RENAME_MESSAGE = "emutils.world_map.rename_message";
    public static final String WORLD_MAP_RENAME_PLACEHOLDER = "emutils.world_map.rename_placeholder";
    public static final String WORLD_MAP_RENAME_CONFIRM = "emutils.world_map.rename_confirm";
    public static final String WORLD_MAP_RENAME_EMPTY = "emutils.world_map.rename_empty";
    public static final String WORLD_MAP_THIS_WORLD = "emutils.world_map.this_world";
    public static final String WORLD_MAP_NEW_WORLD = "emutils.world_map.new_world";
    public static final String WORLD_MAP_DELETE_WORLD = "emutils.world_map.delete_world";
    public static final String WORLD_MAP_CONFIRM_DELETE_WORLD = "emutils.world_map.confirm_delete_world";
    public static final String WORLD_MAP_OPEN_WAYPOINTS = "emutils.world_map.open_waypoints";
    public static final String WORLD_MAP_OPEN_SETTINGS = "emutils.world_map.open_settings";
    public static final String HUD_LOOK_AT_POSITION = "emutils.hud.look_at.position";
    public static final String HUD_LOOK_AT_HARDNESS = "emutils.hud.look_at.hardness";
    public static final String HUD_LOOK_AT_BREAK_TIME = "emutils.hud.look_at.break_time";
    public static final String HUD_LOOK_AT_TOOL = "emutils.hud.look_at.tool";
    public static final String HUD_LOOK_AT_HARVEST = "emutils.hud.look_at.harvest";
    public static final String HUD_LOOK_AT_HEALTH = "emutils.hud.look_at.health";
    public static final String HUD_LOOK_AT_ARMOR = "emutils.hud.look_at.armor";
    public static final String HUD_LOOK_AT_UNBREAKABLE = "emutils.hud.look_at.unbreakable";
    public static final String HUD_LOOK_AT_NEVER = "emutils.hud.look_at.never";
    public static final String HUD_LOOK_AT_INSTANT = "emutils.hud.look_at.instant";
    public static final String HUD_LOOK_AT_ANY_TOOL = "emutils.hud.look_at.any_tool";
    public static final String HUD_LOOK_AT_TOOL_TIER = "emutils.hud.look_at.tool_tier";

    public static final String SUFFIX_SECONDS = "emutils.suffix.seconds";
    public static final String SUFFIX_PERCENT = "emutils.suffix.percent";
    public static final String SUFFIX_MULTIPLIER = "emutils.suffix.multiplier";
    public static final String SUFFIX_DEGREES = "emutils.suffix.degrees";

    public static final String CHAT_COPY_SUCCESS = "emutils.chat.copy.success";
    public static final String CHAT_SCREENSHOT_COPY_SUCCESS =
        "emutils.chat.screenshot.copy.success";
    public static final String CHAT_SCREENSHOT_COPY_FAILURE =
        "emutils.chat.screenshot.copy.failure";
    public static final String CHAT_SCREENSHOT_DELETE_SUCCESS =
        "emutils.chat.screenshot.delete.success";
    public static final String CHAT_SCREENSHOT_DELETE_FAILURE =
        "emutils.chat.screenshot.delete.failure";
    public static final String CHAT_SCREENSHOT_SAVED =
        "emutils.chat.screenshot.saved";
    public static final String CHAT_ACTION_COPY = "emutils.chat.action.copy";
    public static final String CHAT_ACTION_OPEN = "emutils.chat.action.open";
    public static final String CHAT_ACTION_FOLDER =
        "emutils.chat.action.folder";
    public static final String CHAT_HOVER_COPY_SCREENSHOT =
        "emutils.chat.hover.copy_screenshot";
    public static final String CHAT_HOVER_OPEN_IMAGE =
        "emutils.chat.hover.open_image";
    public static final String CHAT_HOVER_OPEN_FOLDER =
        "emutils.chat.hover.open_folder";
    public static final String CHAT_MENTION_TOAST_TITLE =
        "emutils.chat.mention.toast.title";
    public static final String CHAT_MENTION_TOAST_DESCRIPTION =
        "emutils.chat.mention.toast.description";

    public static final String GALLERY_EMPTY = "emutils.gallery.empty";
    public static final String GALLERY_ACTION_DELETE =
        "emutils.gallery.action.delete";
    public static final String GALLERY_DELETE_TITLE =
        "emutils.gallery.delete.title";
    public static final String GALLERY_DELETE_MESSAGE =
        "emutils.gallery.delete.message";
    public static final String GALLERY_SORT_NEWEST_FIRST =
        "emutils.gallery.sort.newest_first";
    public static final String GALLERY_SORT_OLDEST_FIRST =
        "emutils.gallery.sort.oldest_first";

    public static final String DEATH_LABEL_LAST =
        "emutils.death_waypoint.label.last";
    public static final String DEATH_LABEL_NUMBERED =
        "emutils.death_waypoint.label.numbered";
    public static final String DEATH_DISTANCE =
        "emutils.death_waypoint.distance";
    public static final String DEATH_PROMPT = "emutils.death_waypoint.prompt";
    public static final String DEATH_ACTION_REMOVE =
        "emutils.death_waypoint.action.remove";
    public static final String DEATH_ACTION_KEEP =
        "emutils.death_waypoint.action.keep";
    public static final String DEATH_ACTION_COPY_COORDS =
        "emutils.death_waypoint.action.copy_coords";
    public static final String DEATH_HOVER_REMOVE =
        "emutils.death_waypoint.hover.remove";
    public static final String DEATH_HOVER_KEEP =
        "emutils.death_waypoint.hover.keep";
    public static final String DEATH_CLEARED = "emutils.death_waypoint.cleared";
    public static final String DEATH_KEPT = "emutils.death_waypoint.kept";
    public static final String DEATH_CLEARED_WORLD =
        "emutils.death_waypoint.cleared_world";
    public static final String DEATH_NONE_WORLD =
        "emutils.death_waypoint.none_world";
    public static final String DEATH_COORDS_COPIED =
        "emutils.death_waypoint.coords_copied";
    public static final String DEATH_COORD_FORMAT_PLAIN =
        "emutils.death_waypoint.coord_format.plain";
    public static final String DEATH_COORD_FORMAT_COMMA =
        "emutils.death_waypoint.coord_format.comma";
    public static final String DEATH_COORD_FORMAT_TP_COMMAND =
        "emutils.death_waypoint.coord_format.tp_command";

    // Waypoint system (new unified)
    public static final String HUB_WAYPOINTS = "emutils.hub.waypoints";
    public static final String SCREEN_ADD_WAYPOINT =
        "emutils.screen.add_waypoint";
    public static final String OPTION_WAYPOINTS = "emutils.option.waypoints";
    public static final String OPTION_WAYPOINT_AUTO_COPY =
        "emutils.option.waypoint_auto_copy";
    public static final String OPTION_WAYPOINT_COORD_FORMAT =
        "emutils.option.waypoint_coord_format";
    public static final String OPTION_WAYPOINT_DEFAULT_DEATH_COLOR =
        "emutils.option.waypoint_default_death_color";
    public static final String OPTION_WAYPOINT_DEFAULT_CUSTOM_COLOR =
        "emutils.option.waypoint_default_custom_color";
    public static final String OPTION_ADD_WAYPOINT =
        "emutils.option.add_waypoint";
    public static final String WAYPOINT_TYPE_DEATH =
        "emutils.waypoint.type.death";
    public static final String WAYPOINT_TYPE_CUSTOM =
        "emutils.waypoint.type.custom";
    public static final String WAYPOINT_DEFAULT_DEATH_LABEL =
        "emutils.waypoint.default_death_label";
    public static final String WAYPOINT_DISTANCE = "emutils.waypoint.distance";
    public static final String WAYPOINT_DISTANCE_SHORT =
        "emutils.waypoint.distance_short";
    public static final String WAYPOINT_PROMPT = "emutils.waypoint.prompt";
    public static final String WAYPOINT_ACTION_REMOVE =
        "emutils.waypoint.action.remove";
    public static final String WAYPOINT_ACTION_KEEP =
        "emutils.waypoint.action.keep";
    public static final String WAYPOINT_ACTION_COPY_COORDS =
        "emutils.waypoint.action.copy_coords";
    public static final String WAYPOINT_ACTION_HIDE =
        "emutils.waypoint.action.hide";
    public static final String WAYPOINT_ACTION_SHOW =
        "emutils.waypoint.action.show";
    public static final String WAYPOINT_HOVER_REMOVE =
        "emutils.waypoint.hover.remove";
    public static final String WAYPOINT_HOVER_KEEP =
        "emutils.waypoint.hover.keep";
    public static final String WAYPOINT_CLEARED = "emutils.waypoint.cleared";
    public static final String WAYPOINT_KEPT = "emutils.waypoint.kept";
    public static final String WAYPOINT_SAVE_FAILED =
        "emutils.waypoint.save_failed";
    public static final String WAYPOINT_CLEARED_WORLD =
        "emutils.waypoint.cleared_world";
    public static final String WAYPOINT_NONE_WORLD =
        "emutils.waypoint.none_world";
    public static final String WAYPOINT_COORDS_COPIED =
        "emutils.waypoint.coords_copied";
    public static final String COORDS_COPIED = "emutils.coords_copied";
    public static final String OPTION_BEACON_RADIUS_RANGE =
        "emutils.option.beacon_radius_range";
    public static final String OPTION_BEACON_RADIUS_ACTIVE_ONLY =
        "emutils.option.beacon_radius_active_only";
    public static final String OPTION_BEACON_RADIUS_GRID_SPACING =
        "emutils.option.beacon_radius_grid_spacing";
    public static final String OPTION_BEACON_RADIUS_LINE_WIDTH =
        "emutils.option.beacon_radius_line_width";
    public static final String OPTION_BEACON_RADIUS_XAERO =
        "emutils.option.beacon_radius_xaero";
    public static final String SUFFIX_PIXELS = "emutils.suffix.pixels";
    public static final String OPTION_LIGHT_LEVEL_RANGE =
        "emutils.option.light_level_range";
    public static final String OPTION_LIGHT_LEVEL_SPAWNABLE_ONLY =
        "emutils.option.light_level_spawnable_only";
    public static final String SUFFIX_CHUNKS = "emutils.suffix.chunks";
    public static final String SUFFIX_BLOCKS = "emutils.suffix.blocks";
    public static final String OPTION_ANTI_DURABILITY_UNIT =
        "emutils.option.anti_durability_unit";
    public static final String OPTION_ANTI_DURABILITY_UNIT_DURABILITY =
        "emutils.option.anti_durability_unit.durability";
    public static final String OPTION_ANTI_DURABILITY_UNIT_PERCENT =
        "emutils.option.anti_durability_unit.percent";
    public static final String OPTION_ANTI_DURABILITY_PROTECT_AT =
        "emutils.option.anti_durability_protect_at";
    public static final String OPTION_ANTI_DURABILITY_WARNING =
        "emutils.option.anti_durability_warning";
    public static final String OPTION_ANTI_DURABILITY_WARN_AT =
        "emutils.option.anti_durability_warn_at";
    public static final String ANTI_DURABILITY_WARNING =
        "emutils.anti_durability.warning";
    public static final String COORDS_COPIED_CAMERA =
        "emutils.coords_copied.camera";
    public static final String OPTION_COPY_COORDINATES_FEEDBACK =
        "emutils.option.copy_coordinates_feedback";
    public static final String WAYPOINT_COORD_FORMAT_PLAIN =
        "emutils.waypoint.coord_format.plain";
    public static final String WAYPOINT_COORD_FORMAT_COMMA =
        "emutils.waypoint.coord_format.comma";
    public static final String WAYPOINT_COORD_FORMAT_TP_COMMAND =
        "emutils.waypoint.coord_format.tp_command";
    public static final String WAYPOINT_LABEL_PLACEHOLDER =
        "emutils.waypoint.label_placeholder";
    public static final String WAYPOINT_ADDED = "emutils.waypoint.added";

    public static final String RECONNECT_UNAVAILABLE =
        "emutils.reconnect.unavailable";
    public static final String RECONNECT_COUNTDOWN =
        "emutils.reconnect.countdown";
    public static final String RECONNECT_COUNTDOWN_ATTEMPTS =
        "emutils.reconnect.countdown_attempts";
    public static final String RECONNECT_RETRYING =
        "emutils.reconnect.retrying";
    public static final String RECONNECT_EXHAUSTED =
        "emutils.reconnect.exhausted";
    public static final String RECONNECT_MANUAL =
        "emutils.reconnect.manual";

    public static final String PACK_SECTION_INSTALLED =
        "emutils.pack.section.installed";
    public static final String PACK_SECTION_SEARCH =
        "emutils.pack.section.search";
    public static final String PACK_SECTION_INSTALLED_EMPTY_PACKS =
        "emutils.pack.section.installed_empty_packs";
    public static final String PACK_SECTION_INSTALLED_EMPTY_SHADERS =
        "emutils.pack.section.installed_empty_shaders";
    public static final String PACK_SECTION_SEARCH_HINT =
        "emutils.pack.section.search_hint";
    public static final String PACK_STATUS_NOT_INSTALLED =
        "emutils.pack.status.not_installed";
    public static final String PACK_TAB_RESOURCE_PACKS =
        "emutils.pack.tab.resource_packs";
    public static final String PACK_TAB_SHADER_PACKS =
        "emutils.pack.tab.shader_packs";
    public static final String PACK_TAB_INSTALLED =
        "emutils.pack.tab.installed";
    public static final String PACK_TAB_MODRINTH = "emutils.pack.tab.modrinth";
    public static final String PACK_SEARCH_PLACEHOLDER =
        "emutils.pack.search.placeholder";
    public static final String PACK_REFRESH = "emutils.pack.action.refresh";
    public static final String PACK_DOWNLOAD = "emutils.pack.action.download";
    public static final String PACK_DELETE = "emutils.pack.action.delete";
    public static final String PACK_ENABLE = "emutils.pack.action.enable";
    public static final String PACK_DISABLE = "emutils.pack.action.disable";
    public static final String PACK_APPLY = "emutils.pack.action.apply";
    public static final String PACK_TURN_OFF = "emutils.pack.action.turn_off";
    public static final String PACK_SHADER_APPLIED =
        "emutils.pack.shader.applied";
    public static final String PACK_SHADER_APPLY_FAILED =
        "emutils.pack.shader.apply_failed";
    public static final String PACK_SHADER_DISABLED =
        "emutils.pack.shader.disabled";
    public static final String PACK_SHADER_DISABLE_FAILED =
        "emutils.pack.shader.disable_failed";
    public static final String PACK_OPEN_IRIS = "emutils.pack.action.open_iris";
    public static final String PACK_STATUS_INSTALLED =
        "emutils.pack.status.installed";
    public static final String PACK_STATUS_ENABLED =
        "emutils.pack.status.enabled";
    public static final String PACK_STATUS_SELECTED =
        "emutils.pack.status.selected";
    public static final String PACK_STATUS_IDLE = "emutils.pack.status.idle";
    public static final String PACK_STATUS_LOADING =
        "emutils.pack.status.loading";
    public static final String PACK_STATUS_EMPTY_PACKS =
        "emutils.pack.status.empty_packs";
    public static final String PACK_STATUS_EMPTY_SHADERS =
        "emutils.pack.status.empty_shaders";
    public static final String PACK_STATUS_IRIS_REQUIRED =
        "emutils.pack.status.iris_required";
    public static final String PACK_ERROR = "emutils.pack.error";
    public static final String PACK_DELETE_TITLE = "emutils.pack.delete.title";
    public static final String PACK_DELETE_MESSAGE =
        "emutils.pack.delete.message";
    public static final String SCRIPT_MANAGER_REQUIRES_MINESCRIPT =
        "emutils.script_manager.requires_minescript";
    public static final String SCRIPT_MANAGER_EMPTY =
        "emutils.script_manager.empty";
    public static final String SCRIPT_MANAGER_READY =
        "emutils.script_manager.ready";
    public static final String SCRIPT_MANAGER_OPEN_FOLDER =
        "emutils.script_manager.open_folder";
    public static final String SCRIPT_MANAGER_NEW_SCRIPT =
        "emutils.script_manager.new_script";
    public static final String SCRIPT_MANAGER_REFRESH =
        "emutils.script_manager.refresh";
    public static final String SCRIPT_MANAGER_RUN =
        "emutils.script_manager.run";
    public static final String SCRIPT_MANAGER_SAVE =
        "emutils.script_manager.save";
    public static final String SCRIPT_MANAGER_SET_KEYBIND =
        "emutils.script_manager.set_keybind";
    public static final String SCRIPT_MANAGER_CLEAR_KEYBIND =
        "emutils.script_manager.clear_keybind";
    public static final String SCRIPT_MANAGER_DELETE =
        "emutils.script_manager.delete";
    public static final String SCRIPT_MANAGER_DELETE_TITLE =
        "emutils.script_manager.delete_title";
    public static final String SCRIPT_MANAGER_DELETE_MESSAGE =
        "emutils.script_manager.delete_message";
    public static final String SCRIPT_MANAGER_DELETED =
        "emutils.script_manager.deleted";
    public static final String SCRIPT_MANAGER_CREATE =
        "emutils.script_manager.create";
    public static final String SCRIPT_MANAGER_CREATE_HINT =
        "emutils.script_manager.create_hint";
    public static final String SCRIPT_MANAGER_LOADED =
        "emutils.script_manager.loaded";
    public static final String SCRIPT_MANAGER_READ_ONLY =
        "emutils.script_manager.read_only";
    public static final String SCRIPT_MANAGER_SAVED =
        "emutils.script_manager.saved";
    public static final String SCRIPT_MANAGER_RUNNING =
        "emutils.script_manager.running";
    public static final String SCRIPT_MANAGER_STOPPED =
        "emutils.script_manager.stopped";
    public static final String SCRIPT_MANAGER_UNSAFE_COMMAND =
        "emutils.script_manager.unsafe_command";
    public static final String SCRIPT_MANAGER_CAPTURE_KEY =
        "emutils.script_manager.capture_key";
    public static final String SCRIPT_MANAGER_KEYBIND_SET =
        "emutils.script_manager.keybind_set";
    public static final String SCRIPT_MANAGER_KEYBIND_CLEARED =
        "emutils.script_manager.keybind_cleared";
    public static final String SCRIPT_MANAGER_KEYBIND_TITLE =
        "emutils.script_manager.keybind_title";
    public static final String SCRIPT_MANAGER_KEYBIND_HINT =
        "emutils.script_manager.keybind_hint";
    public static final String SCRIPT_MANAGER_KEYBIND_UNSET =
        "emutils.script_manager.keybind_unset";
    public static final String SCRIPT_MANAGER_KEYBIND_PREVIEW =
        "emutils.script_manager.keybind_preview";
    public static final String SCRIPT_MANAGER_DUPLICATE_TITLE =
        "emutils.script_manager.duplicate_title";
    public static final String SCRIPT_MANAGER_DUPLICATE_MESSAGE =
        "emutils.script_manager.duplicate_message";
    public static final String SCRIPT_MANAGER_REPLACE_KEYBIND =
        "emutils.script_manager.replace_keybind";
    public static final String SCRIPT_MANAGER_UNSAVED_TITLE =
        "emutils.script_manager.unsaved_title";
    public static final String SCRIPT_MANAGER_UNSAVED_MESSAGE =
        "emutils.script_manager.unsaved_message";
    public static final String SCRIPT_MANAGER_DISCARD =
        "emutils.script_manager.discard";
    public static final String COMMAND_SHORTCUT_NONE =
        "emutils.command_shortcut.none";
    public static final String COMMAND_SHORTCUT_ACTION_EDIT =
        "emutils.command_shortcut.action.edit";
    public static final String COMMAND_SHORTCUT_ACTION_DELETE =
        "emutils.command_shortcut.action.delete";
    public static final String COMMAND_SHORTCUT_ACTION_SAVE =
        "emutils.command_shortcut.action.save";
    public static final String COMMAND_SHORTCUT_TYPE_COMMAND =
        "emutils.command_shortcut.type.command";
    public static final String COMMAND_SHORTCUT_TYPE_CHAT =
        "emutils.command_shortcut.type.chat";
    public static final String COMMAND_SHORTCUT_FIELD_NAME =
        "emutils.command_shortcut.field.name";
    public static final String COMMAND_SHORTCUT_FIELD_TEXT =
        "emutils.command_shortcut.field.text";
    public static final String COMMAND_SHORTCUT_NAME_PLACEHOLDER =
        "emutils.command_shortcut.name_placeholder";
    public static final String COMMAND_SHORTCUT_TEXT_PLACEHOLDER =
        "emutils.command_shortcut.text_placeholder";
    public static final String COMMAND_SHORTCUT_KEY_UNSET =
        "emutils.command_shortcut.key_unset";
    public static final String COMMAND_SHORTCUT_KEY_VALUE =
        "emutils.command_shortcut.key_value";
    public static final String COMMAND_SHORTCUT_COMMAND_VALUE =
        "emutils.command_shortcut.command_value";
    public static final String COMMAND_SHORTCUT_CAPTURE_KEY =
        "emutils.command_shortcut.capture_key";
    public static final String COMMAND_SHORTCUT_TEXT_REQUIRED =
        "emutils.command_shortcut.text_required";
    public static final String COMMAND_SHORTCUT_KEY_REQUIRED =
        "emutils.command_shortcut.key_required";
    public static final String COMMAND_SHORTCUT_DUPLICATE_KEY =
        "emutils.command_shortcut.duplicate_key";
    public static final String COMMAND_SHORTCUT_CLEAR_TITLE =
        "emutils.command_shortcut.clear_title";
    public static final String COMMAND_SHORTCUT_CLEAR_MESSAGE =
        "emutils.command_shortcut.clear_message";

    public static final String COMMAND_FEEDBACK_UNKNOWN_FEATURE =
        "emutils.command.feedback.unknown_feature";
    public static final String COMMAND_FEEDBACK_NOT_TOGGLEABLE =
        "emutils.command.feedback.not_toggleable";
    public static final String COMMAND_FEEDBACK_TOGGLED_ON =
        "emutils.command.feedback.toggled_on";
    public static final String COMMAND_FEEDBACK_TOGGLED_OFF =
        "emutils.command.feedback.toggled_off";
    public static final String COMMAND_FEEDBACK_RESET =
        "emutils.command.feedback.reset";
    public static final String COMMAND_FEEDBACK_NO_RESET =
        "emutils.command.feedback.no_reset";
    public static final String COMMAND_FEEDBACK_EXPORTED =
        "emutils.command.feedback.exported";
    public static final String COMMAND_FEEDBACK_IMPORTED =
        "emutils.command.feedback.imported";
    public static final String COMMAND_FEEDBACK_IMPORT_FAILED =
        "emutils.command.feedback.import_failed";

    public static final String UI_PROFILE_DEFAULT_NAME = "emutils.ui.profile.default_name";
    public static final String UI_PROFILE_BUTTON = "emutils.ui.profile.button";
    public static final String UI_PROFILE_MANAGE = "emutils.ui.profile.manage";
    public static final String UI_PROFILE_MANUAL = "emutils.ui.profile.manual";
    public static final String UI_PROFILE_AUTO_SINGLEPLAYER = "emutils.ui.profile.auto_singleplayer";
    public static final String UI_PROFILE_AUTO_SERVERS = "emutils.ui.profile.auto_servers";
    public static final String UI_PROFILE_AUTO_BOTH = "emutils.ui.profile.auto_both";
    public static final String UI_PROFILE_NEW = "emutils.ui.profile.new";
    public static final String UI_PROFILE_EDIT = "emutils.ui.profile.edit";
    public static final String UI_PROFILE_EDIT_ACTION = "emutils.ui.profile.edit_action";
    public static final String UI_PROFILE_DUPLICATE = "emutils.ui.profile.duplicate";
    public static final String UI_PROFILE_EXPORT = "emutils.ui.profile.export";
    public static final String UI_PROFILE_IMPORT = "emutils.ui.profile.import";
    public static final String UI_PROFILE_IMPORT_TOOLTIP = "emutils.ui.profile.import_tooltip";
    public static final String UI_PROFILE_EXPORTED = "emutils.ui.profile.exported";
    public static final String UI_PROFILE_IMPORTED = "emutils.ui.profile.imported";
    public static final String UI_PROFILE_IMPORT_FAILED = "emutils.ui.profile.import_failed";
    public static final String UI_PROFILE_USE = "emutils.ui.profile.use";
    public static final String UI_PROFILE_ACTIVE = "emutils.ui.profile.active";
    public static final String UI_PROFILE_MOVE_UP = "emutils.ui.profile.move_up";
    public static final String UI_PROFILE_MOVE_DOWN = "emutils.ui.profile.move_down";
    public static final String UI_PROFILE_DEFAULT_CANT_DELETE = "emutils.ui.profile.default_cant_delete";
    public static final String UI_PROFILE_DELETE_TITLE = "emutils.ui.profile.delete_title";
    public static final String UI_PROFILE_DELETE_MESSAGE = "emutils.ui.profile.delete_message";
    public static final String UI_PROFILE_DELETE_ACTIVE_MESSAGE = "emutils.ui.profile.delete_active_message";
    public static final String UI_PROFILE_COUNT = "emutils.ui.profile.count";
    public static final String UI_PROFILE_COUNT_ONE = "emutils.ui.profile.count_one";
    public static final String UI_PROFILE_COPY_NAME = "emutils.ui.profile.copy_name";
    public static final String UI_PROFILE_IMPORTED_NAME = "emutils.ui.profile.imported_name";
    public static final String UI_PROFILE_NAME = "emutils.ui.profile.name";
    public static final String UI_PROFILE_NAME_PLACEHOLDER = "emutils.ui.profile.name_placeholder";
    public static final String UI_PROFILE_LOOK = "emutils.ui.profile.look";
    public static final String UI_PROFILE_START_FROM = "emutils.ui.profile.start_from";
    public static final String UI_PROFILE_START_CURRENT = "emutils.ui.profile.start_current";
    public static final String UI_PROFILE_START_DEFAULTS = "emutils.ui.profile.start_defaults";
    public static final String UI_PROFILE_AUTO = "emutils.ui.profile.auto";
    public static final String UI_PROFILE_SINGLEPLAYER = "emutils.ui.profile.singleplayer";
    public static final String UI_PROFILE_SERVERS_PLACEHOLDER = "emutils.ui.profile.servers_placeholder";
    public static final String UI_PROFILE_SERVERS_HINT = "emutils.ui.profile.servers_hint";
    public static final String UI_PROFILE_TAKES_SERVER = "emutils.ui.profile.takes_server";
    public static final String UI_PROFILE_TAKES_SINGLEPLAYER = "emutils.ui.profile.takes_singleplayer";
    public static final String SCREEN_PROFILES = "emutils.screen.profiles";
    public static final String HUB_FEATURE_PROFILES_DESC = "emutils.hub.feature.profiles.desc";
    public static final String PROFILE_SWITCHED = "emutils.profile.switched";
    public static final String PROFILE_AUTO_SWITCHED = "emutils.profile.auto_switched";
    public static final String PROFILE_SWITCHED_BACK = "emutils.profile.switched_back";
    public static final String PROFILE_SWITCH_FAILED = "emutils.profile.switch_failed";
    public static final String DATA_FILE_UNREADABLE = "emutils.data_file.unreadable";
    public static final String COMMAND_FEEDBACK_PROFILES = "emutils.command.feedback.profiles";
    public static final String COMMAND_FEEDBACK_UNKNOWN_PROFILE = "emutils.command.feedback.unknown_profile";

    public static final String UI_PROFILE_FALLBACK = "emutils.ui.profile.fallback";
    public static final String UI_PROFILE_NAME_TAKEN = "emutils.ui.profile.name_taken";
    public static final String UI_PROFILE_THIS_SERVER = "emutils.ui.profile.this_server";
    public static final String UI_PROFILE_NO_SERVERS = "emutils.ui.profile.no_servers";
    public static final String UI_PROFILE_RESET = "emutils.ui.profile.reset";
    public static final String UI_PROFILE_RESET_TITLE = "emutils.ui.profile.reset_title";
    public static final String UI_PROFILE_RESET_MESSAGE = "emutils.ui.profile.reset_message";
    public static final String UI_PROFILE_RESET_DONE = "emutils.ui.profile.reset_done";
    public static final String UI_PROFILE_RESET_FAILED = "emutils.ui.profile.reset_failed";

    public static final String UI_PROFILE_FILTER_SERVERS = "emutils.ui.profile.filter_servers";
    public static final String UI_PROFILE_NO_MATCHING_SERVERS = "emutils.ui.profile.no_matching_servers";

    public static final String UI_PROFILE_UNREADABLE = "emutils.ui.profile.unreadable";

    public static final String UI_PROFILE_SAVE_FAILED = "emutils.ui.profile.save_failed";
    public static final String UI_PROFILE_DUPLICATE_FAILED = "emutils.ui.profile.duplicate_failed";

    public static final String UI_MENUS_TITLE = "emutils.ui.menus.title";
    public static final String HUB_FEATURE_MENUS_DESC = "emutils.hub.feature.menus.desc";
    public static final String UI_MENUS_BUTTON = "emutils.ui.menus.button";
    public static final String UI_MENUS_THEME = "emutils.ui.menus.theme";
    public static final String UI_MENUS_THEME_DARK = "emutils.ui.menus.theme.dark";
    public static final String UI_MENUS_THEME_LIGHT = "emutils.ui.menus.theme.light";
    public static final String UI_MENUS_ACCENT = "emutils.ui.menus.accent";
    public static final String UI_MENUS_ACCENT_CUSTOM = "emutils.ui.menus.accent.custom";
    public static final String UI_MENUS_ACCENT_FROM_PROFILE = "emutils.ui.menus.accent_from_profile";

    public static final String SCREEN_KEYBINDS = "emutils.screen.keybinds";
    public static final String HUB_FEATURE_KEYBINDS_DESC = "emutils.hub.feature.keybinds.desc";
    public static final String UI_KEYBIND_HINT = "emutils.ui.keybind_hint";
    public static final String UI_KEYBIND_CLEAR = "emutils.ui.keybind_clear";
    public static final String UI_KEYBINDS_COUNT = "emutils.ui.keybinds.count";
    public static final String UI_KEYBINDS_COUNT_WITH_CONFLICTS = "emutils.ui.keybinds.count_with_conflicts";
    public static final String UI_KEYBINDS_CONFLICTS = "emutils.ui.keybinds.conflicts";
    public static final String UI_KEYBINDS_CONFLICT_ONE = "emutils.ui.keybinds.conflict_one";
    public static final String UI_KEYBINDS_CONFLICTS_ONLY = "emutils.ui.keybinds.conflicts_only";
    public static final String UI_KEYBINDS_NO_CONFLICTS = "emutils.ui.keybinds.no_conflicts";
    public static final String UI_KEYBINDS_SEARCH = "emutils.ui.keybinds.search";
    public static final String UI_KEYBINDS_RESET_ALL = "emutils.ui.keybinds.reset_all";
    public static final String UI_KEYBINDS_RESET_TITLE = "emutils.ui.keybinds.reset_title";
    public static final String UI_KEYBINDS_RESET_MESSAGE = "emutils.ui.keybinds.reset_message";
    public static final String UI_KEYBINDS_GENERAL = "emutils.ui.keybinds.general";
    public static final String UI_KEYBINDS_SCRIPTS = "emutils.ui.keybinds.scripts";
    public static final String UI_KEYBINDS_SAME_KEY_AS = "emutils.ui.keybinds.same_key_as";
    public static final String UI_KEYBINDS_SAME_KEY_AS_MORE = "emutils.ui.keybinds.same_key_as_more";
    public static final String UI_KEYBINDS_BUTTON = "emutils.ui.keybinds.button";
    public static final String UI_MENUS_FONT = "emutils.ui.menus.font";
    public static final String UI_MENUS_CODE_FONT = "emutils.ui.menus.code_font";
    public static final String UI_MENUS_CODE_SIZE = "emutils.ui.menus.code_size";

    public static final String UI_MENUS_TEXT_SIZE = "emutils.ui.menus.text_size";
    public static final String UI_MENUS_MOTION = "emutils.ui.menus.motion";
    public static final String UI_MENUS_BLUR = "emutils.ui.menus.blur";
    public static final String UI_MENUS_DIM = "emutils.ui.menus.dim";
    public static final String UI_MENUS_PANEL_OPACITY = "emutils.ui.menus.panel_opacity";
    public static final String UI_MENUS_ROUNDNESS = "emutils.ui.menus.roundness";
    public static final String UI_MENUS_COMPACT_CARDS = "emutils.ui.menus.compact_cards";
    public static final String UI_MENUS_REMEMBER_POSITION = "emutils.ui.menus.remember_position";
    public static final String UI_MENUS_CATEGORY_COLORS = "emutils.ui.menus.category_colors";
    public static final String UI_MENUS_HIGH_CONTRAST = "emutils.ui.menus.high_contrast";

    public static final String UI_MENUS_SECTION_COLORS = "emutils.ui.menus.section.colors";
    public static final String UI_MENUS_SECTION_FONTS = "emutils.ui.menus.section.fonts";
    public static final String UI_MENUS_SECTION_LAYOUT = "emutils.ui.menus.section.layout";
    public static final String UI_MENUS_SECTION_EFFECTS = "emutils.ui.menus.section.effects";

    private EMUtilsTexts() {}

    public static MutableComponent greenPrefix() {
        return (MutableComponent) EmUtilsChatPrefix.prefix();
    }

    public static Component toggleLabel(String optionKey) {
        return Component.translatable(optionKey);
    }
}
