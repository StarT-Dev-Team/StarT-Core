package com.startechnology.start_core.integration.emi;

import dev.emi.emi.api.stack.EmiStack;

import net.minecraft.nbt.CompoundTag;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Shares equal crafting remainders between recipes. EMI only changes remainders on copies, so sharing is safe. */
public final class EmiRemainderInterner {

    private static final Map<Key, EmiStack> REMAINDERS = new ConcurrentHashMap<>();

    private EmiRemainderInterner() {}

    public static EmiStack intern(EmiStack stack) {
        EmiStack known = REMAINDERS.putIfAbsent(new Key(stack.getKey(), stack.getNbt(), stack.getAmount()), stack);
        return (known == null) ? stack : known;
    }

    public static void clear() {
        REMAINDERS.clear();
    }

    private record Key(Object key, @Nullable CompoundTag nbt, long amount) {}
}
