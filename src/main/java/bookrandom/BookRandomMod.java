package bookrandom;

import java.util.Random;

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
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public class BookRandomMod implements ModInitializer {

    public static final Item BOOK_RANDOM =
            new BookRandomItem(new Item.Settings().group(ItemGroup.MISC).maxCount(16));

    @Override
    public void onInitialize() {
        Registry.register(Registry.ITEM, new Identifier("bookrandom", "book_random"), BOOK_RANDOM);
    }

    public static class BookRandomItem extends Item {
        // Алфавит как в Вавилонской библиотеке: 26 букв, пробел, запятая, точка
        private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz ,.";
        private static final int LENGTH = 102;

        public BookRandomItem(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack self = user.getStackInHand(hand);

            if (!world.isClient) {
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

                self.decrement(1);
                if (!user.inventory.insertStack(book)) {
                    user.dropItem(book, false);
                }
            }
            return TypedActionResult.success(self);
        }
    }
}
