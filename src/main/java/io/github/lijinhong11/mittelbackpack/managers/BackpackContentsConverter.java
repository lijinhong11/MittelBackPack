package io.github.lijinhong11.mittelbackpack.managers;

import io.github.lijinhong11.mdatabase.serialization.ObjectConverter;
import io.github.lijinhong11.mittelbackpack.api.objects.BackpackContents;

public class BackpackContentsConverter implements ObjectConverter<BackpackContents> {
    @Override
    public BackpackContents convert(Object o) {
        if (o instanceof String s) {

        }
    }

    @Override
    public Object convertBack(Object o) {
        if (o instanceof BackpackContents bc) {

        }

        return o;
    }

    @Override
    public String getSqlType() {
        return "TEXT";
    }
}
