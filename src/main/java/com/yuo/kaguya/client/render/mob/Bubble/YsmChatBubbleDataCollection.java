package com.yuo.kaguya.client.render.mob.Bubble;

import it.unimi.dsi.fastutil.longs.*;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

public record YsmChatBubbleDataCollection(Long2ObjectSortedMap<IYsmChatBubbleData> chatBubbles) {
    public static final int MAX_SIZE = 5;

    public YsmChatBubbleDataCollection(Long2ObjectSortedMap<IYsmChatBubbleData> chatBubbles) {
        this.chatBubbles = chatBubbles;
    }

    public static YsmChatBubbleDataCollection getEmptyCollection() {
        return new YsmChatBubbleDataCollection(new Long2ObjectAVLTreeMap());
    }

    public long add(IYsmChatBubbleData chatBubbleData) {
        long existTime = System.currentTimeMillis() + (long)chatBubbleData.existTick() * 50L;
        if (this.chatBubbles.size() >= 5) {
            return this.addWhenFull(chatBubbleData, existTime);
        } else {
            this.chatBubbles.put(existTime, chatBubbleData);
            return existTime;
        }
    }

    private long addWhenFull(IYsmChatBubbleData chatBubbleData, long existTime) {
        long remove = -1L;
        ObjectBidirectionalIterator var6 = this.chatBubbles.long2ObjectEntrySet().iterator();

        while(var6.hasNext()) {
            Long2ObjectMap.Entry<IYsmChatBubbleData> entry = (Long2ObjectMap.Entry)var6.next();
            long key = entry.getLongKey();
            IYsmChatBubbleData value = (IYsmChatBubbleData)entry.getValue();
            if (value.priority() <= chatBubbleData.priority()) {
                remove = key;
                break;
            }
        }

        if (remove != -1L) {
            this.chatBubbles.remove(remove);
            this.chatBubbles.put(existTime, chatBubbleData);
            return existTime;
        } else {
            return -1L;
        }
    }

    public boolean update() {
        long currentTime = System.currentTimeMillis();
        LongBidirectionalIterator iterator = this.chatBubbles.keySet().iterator();

        boolean dirty;
        for(dirty = false; iterator.hasNext(); dirty = true) {
            long time = iterator.nextLong();
            if (currentTime - time <= 0L) {
                return dirty;
            }

            iterator.remove();
        }

        return dirty;
    }

    public int size() {
        return this.chatBubbles.size();
    }

    public LongSortedSet keySet() {
        return this.chatBubbles.keySet();
    }

    public IYsmChatBubbleData get(long key) {
        return (IYsmChatBubbleData)this.chatBubbles.get(key);
    }

    public boolean containsKey(long key) {
        return this.chatBubbles.containsKey(key);
    }

    public void remove(long key) {
        this.chatBubbles.remove(key);
    }

    public void put(long key, IYsmChatBubbleData bubble) {
        this.chatBubbles.put(key, bubble);
    }

    public boolean isEmpty() {
        return this.chatBubbles == null || this.chatBubbles.isEmpty();
    }

    public IYsmChatBubbleData getFirst() {
        return (IYsmChatBubbleData)this.chatBubbles.get(this.chatBubbles.firstLongKey());
    }

    public IYsmChatBubbleData getLast() {
        return (IYsmChatBubbleData)this.chatBubbles.get(this.chatBubbles.lastLongKey());
    }

    public ObjectIterator<IYsmChatBubbleData> iterator() {
        return this.chatBubbles.values().iterator();
    }

    public Long2ObjectSortedMap<IYsmChatBubbleData> chatBubbles() {
        return this.chatBubbles;
    }
}
