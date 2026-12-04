package bookrandom;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class BookRandomMod implements ModInitializer {

    // Алфавит как в Вавилонской библиотеке: 26 букв, пробел, запятая, точка
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz ,.";
    // Сколько символов в книге
    private static final int LENGTH = 100;
    // Пауза между книгами в тиках (20 тиков = 1 секунда)
    private static final int COOLDOWN_TICKS = 5;

    // Предмет без своего поведения при ПКМ: вся логика на ЛКМ в миксине
    public static final Item BOOK_RANDOM = new Item(new Item.Settings().group(ItemGroup.MISC).maxCount(1));

    private static final Map<UUID, Integer> LAST_GIVEN = new HashMap<>();

    @Override
    public void onInitialize() {
        Registry.register(Registry.ITEM, new Identifier("bookrandom", "book_random"), BOOK_RANDOM);
    }

    /** Вызывается на сервере при каждом взмахе рукой (ЛКМ). */
    public static void onLeftClick(PlayerEntity player) {
        // Только если в руке Book Random
        if (player.getMainHandStack().getItem() != BOOK_RANDOM) {
            return;
        }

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
