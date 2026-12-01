package space.qouve.config;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public final class Messages {
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private Messages() {}

    public static String raw(String key) {
        return Settings.message(key);
    }

    public static Component get(String key, TagResolver... resolvers) {
        return MINI.deserialize(raw(key), resolvers);
    }

    public static void send(Audience audience, String key, TagResolver... resolvers) {
        if (raw(key).isEmpty()) return;
        audience.sendMessage(get(key, resolvers));
    }

    public static TagResolver text(String name, Object value) {
        return Placeholder.unparsed(name, String.valueOf(value));
    }

    public static TagResolver markup(String name, String value) {
        return Placeholder.parsed(name, value);
    }
}
