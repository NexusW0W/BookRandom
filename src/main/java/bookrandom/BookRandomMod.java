package bookrandom;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class BookRandomMod implements ModInitializer {

    // Алфавит как в Вавилонской библиотеке: 26 букв, пробел, запятая, точка
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz ,.";
    // Сколько символов в книге
    private static final int LENGTH = 100;
    // Пауза между книгами в тиках (20 тиков = 1 секунда), чтобы не засыпать инвентарь
    private static final int COOLDOWN_TICKS = 5;

    private static final Map<UUID, Integer> LAST_GIVEN = new HashMap<>();

    @Override
    public void onInitialize() {
        // ничего не нужно: всё делает миксин
    }

    /** Вызывается на сервере при каждом взмахе рукой (ЛКМ). */
    public static void onLeftClick(PlayerEntity player) {
        int now = player.age;
        Integer last = LAST_GIVEN.get(player.getUuid());
        if (last != null && now >= last && now - last < COOLDOWN_TICKS) {
            return;
        }
        LAST_GIVEN.put(player.getUuid(), now);

        Random random = new Random();
        long seed = random.nextLong();
        random.setSeed(seed);

        StringBuilder text = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            text.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }

        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", "Babel " + Long.toHexString(seed).toUpperCase());
        tag.putString("author", "Library of Babel");
        ListTag pages = new ListTag();
        pages.add(StringTag.of(Text.Serializer.toJson(new LiteralText(text.toString()))));
        tag.put("pages", pages);

        if (!player.inventory.insertStack(book)) {
            player.dropItem(book, false);
        }
    }
}
