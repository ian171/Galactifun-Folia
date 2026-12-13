package io.github.addoncommunity.galactifun.util;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import javax.annotation.Nonnull;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Helper for PersistentDataContainer operations
 * Replaces InfinityLib's PersistentType
 *
 * @author Galactifun Team
 */
public final class PersistentDataHelper {

    private PersistentDataHelper() {}

    /**
     * PersistentDataType for List<String>
     */
    public static final PersistentDataType<String, List<String>> STRING_LIST = new PersistentDataType<String, List<String>>() {
        @Nonnull
        @Override
        public Class<String> getPrimitiveType() {
            return String.class;
        }

        @Nonnull
        @Override
        public Class<List<String>> getComplexType() {
            return (Class<List<String>>) (Class<?>) List.class;
        }

        @Nonnull
        @Override
        public String toPrimitive(@Nonnull List<String> complex, @Nonnull PersistentDataAdapterContext context) {
            return String.join("\n", complex);
        }

        @Nonnull
        @Override
        public List<String> fromPrimitive(@Nonnull String primitive, @Nonnull PersistentDataAdapterContext context) {
            return List.of(primitive.split("\n"));
        }
    };

    /**
     * PersistentDataType for boolean
     */
    public static final PersistentDataType<Byte, Boolean> BOOLEAN = new PersistentDataType<Byte, Boolean>() {
        @Nonnull
        @Override
        public Class<Byte> getPrimitiveType() {
            return Byte.class;
        }

        @Nonnull
        @Override
        public Class<Boolean> getComplexType() {
            return Boolean.class;
        }

        @Nonnull
        @Override
        public Byte toPrimitive(@Nonnull Boolean complex, @Nonnull PersistentDataAdapterContext context) {
            return (byte) (complex ? 1 : 0);
        }

        @Nonnull
        @Override
        public Boolean fromPrimitive(@Nonnull Byte primitive, @Nonnull PersistentDataAdapterContext context) {
            return primitive != 0;
        }
    };

    /**
     * PersistentDataType for List<ItemStack>
     */
    public static final PersistentDataType<String, List<ItemStack>> ITEM_STACK_LIST = new PersistentDataType<String, List<ItemStack>>() {
        @Nonnull
        @Override
        public Class<String> getPrimitiveType() {
            return String.class;
        }

        @Nonnull
        @Override
        public Class<List<ItemStack>> getComplexType() {
            return (Class<List<ItemStack>>) (Class<?>) List.class;
        }

        @Nonnull
        @Override
        public String toPrimitive(@Nonnull List<ItemStack> complex, @Nonnull PersistentDataAdapterContext context) {
            try {
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);

                dataOutput.writeInt(complex.size());
                for (ItemStack item : complex) {
                    dataOutput.writeObject(item);
                }

                dataOutput.close();
                return Base64.getEncoder().encodeToString(outputStream.toByteArray());
            } catch (Exception e) {
                throw new RuntimeException("Failed to serialize ItemStack list", e);
            }
        }

        @Nonnull
        @Override
        public List<ItemStack> fromPrimitive(@Nonnull String primitive, @Nonnull PersistentDataAdapterContext context) {
            try {
                byte[] data = Base64.getDecoder().decode(primitive);
                ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
                BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);

                int size = dataInput.readInt();
                List<ItemStack> items = new ArrayList<>(size);

                for (int i = 0; i < size; i++) {
                    items.add((ItemStack) dataInput.readObject());
                }

                dataInput.close();
                return items;
            } catch (Exception e) {
                throw new RuntimeException("Failed to deserialize ItemStack list", e);
            }
        }
    };

    /**
     * Get or default helper
     */
    public static <T, Z> Z getOrDefault(PersistentDataContainer container, NamespacedKey key,
                                        PersistentDataType<T, Z> type, Z defaultValue) {
        Z value = container.get(key, type);
        return value != null ? value : defaultValue;
    }
}
