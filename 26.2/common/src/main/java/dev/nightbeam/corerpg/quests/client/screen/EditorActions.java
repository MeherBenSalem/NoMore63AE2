package dev.nightbeam.corerpg.quests.client.screen;

import com.google.gson.JsonObject;
import dev.nightbeam.corerpg.quests.book.BookEdits;
import dev.nightbeam.corerpg.quests.book.ObjectKind;
import dev.nightbeam.corerpg.quests.book.QuestBook;
import dev.nightbeam.corerpg.quests.book.QuestObject;
import dev.nightbeam.corerpg.quests.reward.Reward;
import dev.nightbeam.corerpg.quests.task.Task;
import dev.nightbeam.corerpg.quests.client.ClientQuests;
import dev.nightbeam.corerpg.quests.network.Payloads;
import dev.nightbeam.corerpg.quests.platform.Services;
import dev.nightbeam.corerpg.quests.util.Ids;
import dev.nightbeam.corerpg.quests.util.JsonUtil;
import com.google.gson.JsonElement;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Sends editor operations to the server; the server applies them and replays them on every client. */
public final class EditorActions {
    /** Marks a clipboard that holds one copied task or reward (quests use their own clipboard key). */
    private static final String OBJECT_CLIPBOARD_KEY = "corerpg_quests_clipboard_object";
    private static String pendingFocus = "";
    /** Ids of the copies made by this editor's last bulk paste, for "Undo last bulk paste". */
    private static List<String> lastBulkPaste = List.of();

    private EditorActions() {
    }

    public static void send(JsonObject op) {
        if (ClientQuests.editing()) {
            Services.PLATFORM.sendToServer(new Payloads.RequestEdit(JsonUtil.gzip(JsonUtil.COMPACT.toJson(op))));
        }
    }

    /** Creates an object; {@code data} may omit the id (the server picks one). */
    public static void create(ObjectKind kind, String parent, JsonObject data) {
        create(kind, parent, -1, data);
    }

    public static void create(ObjectKind kind, String parent, int index, JsonObject data) {
        if (!data.has("id")) {
            data.addProperty("id", "new");
        }
        send(BookEdits.create(kind, parent, index, data));
    }

    public static void update(QuestObject object) {
        send(BookEdits.update(object.id(), object.propsToJson(ClientQuests.ctx())));
    }

    public static void update(String id, JsonObject data) {
        send(BookEdits.update(id, data));
    }

    public static void delete(String id) {
        send(BookEdits.delete(id));
    }

    public static void move(List<String> ids, double dx, double dy) {
        if (!ids.isEmpty() && (dx != 0 || dy != 0)) {
            send(BookEdits.move(ids, dx, dy));
        }
    }

    public static void reorder(String id, int index) {
        send(BookEdits.reorder(id, index));
    }

    public static void moveToChapter(List<String> ids, String chapter) {
        send(BookEdits.moveToChapter(ids, chapter));
    }

    /** Copies one task or reward, with all its settings, so it can be pasted into several quests at once. */
    public static void copyObject(QuestObject object) {
        String kind = object instanceof Task ? "task" : object instanceof Reward ? "reward" : null;
        if (kind == null) {
            return;
        }
        JsonObject clip = new JsonObject();
        clip.addProperty(OBJECT_CLIPBOARD_KEY, 1);
        clip.addProperty("kind", kind);
        JsonObject data = object.propsToJson(ClientQuests.ctx());
        data.remove("id");
        clip.add("data", data);
        Minecraft.getInstance().keyboardHandler.setClipboard(JsonUtil.COMPACT.toJson(clip));
    }

    /** The copied task or reward on the clipboard, or null. */
    public static @Nullable CopiedObject copiedObject() {
        try {
            JsonElement e = JsonUtil.parse(Minecraft.getInstance().keyboardHandler.getClipboard());
            if (!e.isJsonObject() || !e.getAsJsonObject().has(OBJECT_CLIPBOARD_KEY)) {
                return null;
            }
            JsonObject clip = e.getAsJsonObject();
            ObjectKind kind = ObjectKind.byName(JsonUtil.getString(clip, "kind", ""));
            if ((kind != ObjectKind.TASK && kind != ObjectKind.REWARD) || !clip.has("data") || !clip.get("data").isJsonObject()) {
                return null;
            }
            return new CopiedObject(kind, clip.getAsJsonObject("data"));
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Adds a copy of the task or reward to every quest in {@code questIds}, as one edit. */
    public static void pasteInto(CopiedObject copied, List<String> questIds) {
        QuestBook book = ClientQuests.book();
        if (questIds.isEmpty() || book == null) {
            return;
        }
        Set<String> used = new HashSet<>();
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < questIds.size(); i++) {
            String fresh;
            do {
                fresh = Ids.random();
            } while (book.isIdTaken(fresh) || !used.add(fresh));
            ids.add(fresh);
        }
        lastBulkPaste = List.copyOf(ids);
        send(BookEdits.pasteInto(copied.kind(), copied.data().deepCopy(), questIds, ids));
    }

    /** How many copies "Undo last bulk paste" would remove (those still in the book). */
    public static int lastBulkPasteCount() {
        QuestBook book = ClientQuests.book();
        int n = 0;
        for (String id : lastBulkPaste) {
            if (book != null && book.get(id) != null) {
                n++;
            }
        }
        return n;
    }

    public static void undoLastBulkPaste() {
        if (!lastBulkPaste.isEmpty()) {
            send(BookEdits.deleteMany(lastBulkPaste));
            lastBulkPaste = List.of();
        }
    }

    public record CopiedObject(ObjectKind kind, JsonObject data) {
    }

    public static void changeProgress(String id, boolean complete) {
        Services.PLATFORM.sendToServer(new Payloads.ChangeProgress(id, complete));
    }

    /** Remember to open the next created object when it arrives. */
    public static void focusNextCreated(String hint) {
        pendingFocus = hint;
    }

    public static String takePendingFocus() {
        String s = pendingFocus;
        pendingFocus = "";
        return s;
    }

    public static boolean hasPendingFocus() {
        return !pendingFocus.isEmpty();
    }
}
