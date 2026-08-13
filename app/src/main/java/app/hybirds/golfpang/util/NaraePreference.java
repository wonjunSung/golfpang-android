/*
 * Copyright (c) 2014 WindSekirun(Dong Gil, Seo) in Angeloid, Devs

	Permission is hereby granted, free of charge, to any person
	obtaining a copy of this software and associated documentation
	files (the "Software"), to deal in the Software without
	restriction, including without limitation the rights to use,
	copy, modify, merge, publish, distribute, sublicense, and/or sell
	copies of the Software, and to permit persons to whom the
	Software is furnished to do so, subject to the following
	conditions:

	The above copyright notice and this permission notice shall be
	included in all copies or substantial portions of the Software.

	THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
	EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
	OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
	NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT
	HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
	WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
	FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR
	OTHER DEALINGS IN THE SOFTWARE.
 */

package app.hybirds.golfpang.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SuppressWarnings("ALL")
public class NaraePreference {

    Context mContext;
    String str;
    SharedPreferences.Editor editor;
    SharedPreferences pref;
    ArrayList<String> list;
    char[] target;
    ArrayList<String> keylist = new ArrayList<>();

    static NaraePreference instance = null;

    public static NaraePreference getInstance(Context c) {
        if (instance == null) {
            instance = new NaraePreference(c);
        }
        return instance;
    }

    public static NaraePreference getInstanceRefresh(Context c) {
        instance = new NaraePreference(c);
        return instance;
    }

    public NaraePreference(Context c) {
        mContext = c;
        pref = PreferenceManager.getDefaultSharedPreferences(mContext);
        editor = pref.edit();
        editor.apply();
    }

    public void savetoText() {
        StringBuilder builder = new StringBuilder();
        for (String key : keylist) {
            builder.append("key: ").append(key).append(" value: ").append(pref.getString(key, ""));
            builder.append(System.getProperty("line.separator"));
        }
        for (String key : keylist) {
            builder.append("key: ").append(key).append(" value: ").append(pref.getInt(key, 0));
            builder.append(System.getProperty("line.separator"));
        }
        File file = new File(Environment.getExternalStorageDirectory() + "/palette/" + "narae_pref.txt");

        FileOutputStream stream;
        try {
            stream = new FileOutputStream(file);
            stream.write(builder.toString().getBytes());
            stream.close();
        } catch (IOException e) {
            Log.d(",", "Save Failed");
        }
        Log.d("NaraePreference", "save to " + file);
    }

    public ArrayList<String> getKeylist() {
        return keylist;
    }

    public void put(String key, String value) {
        editor.putString(key, value);
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, CharSequence value) {
        editor.putString(key, String.valueOf(value));
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, boolean value) {
        editor.putBoolean(key, value);
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, int value) {
        editor.putInt(key, value);
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, long value) {
        editor.putLong(key, value);
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, float value) {
        editor.putFloat(key, value);
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, double value) {
        editor.putString(key, String.valueOf(value));
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, char value) {
        editor.putString(key, String.valueOf(value));
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, BigInteger value) {
        editor.putString(key, Arrays.toString(value.toByteArray()));
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, Byte[] value) {
        editor.putString(key, Arrays.toString(value));
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, Set<String> value) {
        editor.putStringSet(key, value);
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, Object value) {
        editor.putString(key, (String) value);
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, ArrayList<String> value) {
        Set<String> list = new HashSet<>(value);
        editor.putStringSet(key, list);
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, String[] value) {
        ArrayList<String> arraylist = new ArrayList<>(Arrays.asList(value));
        Set<String> list = new HashSet<>(arraylist);
        editor.putStringSet(key, list);
        editor.commit();
        keylist.add(key);
    }

    public void put(String key, char[] value) {
        List<Character> chars = new ArrayList<>();
        for (char aValue : value) {
            chars.add(aValue);
        }
        for (Character aChar : chars) {
            list.add(String.valueOf(aChar));
        }
        Set<String> setlist = new HashSet<>(list);
        editor.putStringSet(key, setlist);
        editor.commit();
        keylist.add(key);
    }

    public ArrayList<String> getValue(String key, ArrayList<String> defaultvalue) {
        try {
            return new ArrayList<>(pref.getStringSet(key, null));
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public String[] getValue(String key, String[] defaultvalue) {
        try {
            Set<String> stringSet = pref.getStringSet(key, null);
            return stringSet.toArray(new String[stringSet.size()]);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public char[] getValue(String key, char[] defaultvalue) {
        try {
            ArrayList<String> arraylist = new ArrayList<>(pref.getStringSet(key, null));
            String[] stringlist = (String[]) arraylist.toArray(new String[0]);
            for (int i = 0; i < stringlist.length; i++) {
                target[i] = stringlist[i].charAt(i);
            }
            return target;
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public Set<String> getValue(String key, Set<String> defaultvalue) {
        try {
            return pref.getStringSet(key, defaultvalue);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public String getValue(String key, String defaultvalue) {
        try {
            return pref.getString(key, defaultvalue);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public char getValue(String key, char defaultvalue) {
        try {
            String s = pref.getString(key, String.valueOf(defaultvalue));
            return s.charAt(0);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public CharSequence getValue(String key, CharSequence defaultvalue) {
        try {
            return pref.getString(key, String.valueOf(defaultvalue));
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public BigInteger getValue(String key, BigInteger defaultvalue) {
        try {
            long str = pref.getLong(key, 0);
            return BigInteger.valueOf(str);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public byte[] getValue(String key, byte[] defaultvalue) {
        try {
            str = pref.getString(key, Arrays.toString(defaultvalue));
            return str.getBytes();
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public int getValue(String key, int defaultvalue) {
        try {
            return pref.getInt(key, defaultvalue);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public boolean getValue(String key, boolean defaultvalue) {
        try {
            return pref.getBoolean(key, defaultvalue);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public long getValue(String key, long defaultvalue) {
        try {
            return pref.getLong(key, defaultvalue);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public float getValue(String key, float defaultvalue) {
        try {
            return pref.getFloat(key, defaultvalue);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public double getValue(String key, double defaultvalue) {
        try {
            str = pref.getString(key, String.valueOf(defaultvalue));
            return Double.parseDouble(str);
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public Object getValue(String key, Object defaultvalue) {
        try {
            return pref.getString(key, String.valueOf(defaultvalue));
        } catch (Exception e) {
            return defaultvalue;
        }
    }

    public void delete(String key) {
        editor.remove(key);
        editor.commit();
        if (keylist.contains(key))
            keylist.remove(keylist.indexOf(key));
    }

    public void clear() {
        editor.clear();
        editor.commit();
        keylist.clear();
    }
}