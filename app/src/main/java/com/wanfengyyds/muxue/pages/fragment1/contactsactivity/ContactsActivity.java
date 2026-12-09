package com.wanfengyyds.muxue.pages.fragment1.contactsactivity;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.wanfengyyds.muxue.databinding.ActivityContactsHookBinding;
import com.wanfengyyds.muxue.utils.ClickAnimate;
import com.wanfengyyds.muxue.utils.LogX;

import java.util.ArrayList;
import java.util.List;

public class ContactsActivity extends AppCompatActivity {
    private ActivityContactsHookBinding binding;
    private static final int PERMISSION_REQUEST_CODE = 1001;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContactsHookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        LinearLayout contacts = binding.contacts;

        contacts.setOnClickListener(view -> {
            new ClickAnimate(view);
            checkContactsPermission();
        });
    }

    private void checkContactsPermission() {
        if (ContextCompat.checkSelfPermission(this,
                android.Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.READ_CONTACTS},
                    PERMISSION_REQUEST_CODE);
        } else {
            getAllContacts();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getAllContacts();
            } else {
                Toast.makeText(this, "需要联系人权限才能获取通讯录", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @SuppressLint({"SetTextI18n", "Range"})
    private void getAllContacts() {
        Toast.makeText(this, "获取通讯录中...", Toast.LENGTH_SHORT).show();

        List<String> contactsList = new ArrayList<>();
        ContentResolver resolver = getContentResolver();
        // 查询所有联系人
        Cursor cursor = resolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                null, null, null, null);

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                @SuppressLint("Range") String id = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.Contacts._ID));
                @SuppressLint("Range") String name = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));

                // 获取电话号码
                String phoneNumber = "";
                if (cursor.getInt(cursor.getColumnIndex(
                        ContactsContract.Contacts.HAS_PHONE_NUMBER)) > 0) {
                    Cursor phoneCursor = resolver.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                            new String[]{id},
                            null);

                    if (phoneCursor != null) {
                        while (phoneCursor.moveToNext()) {
                            phoneNumber = phoneCursor.getString(phoneCursor.getColumnIndex(
                                    ContactsContract.CommonDataKinds.Phone.NUMBER));
                            break; // 只取第一个号码
                        }
                        phoneCursor.close();
                    }
                }

                // 获取邮箱
                String email = "";
                Cursor emailCursor = resolver.query(
                        ContactsContract.CommonDataKinds.Email.CONTENT_URI,
                        null,
                        ContactsContract.CommonDataKinds.Email.CONTACT_ID + " = ?",
                        new String[]{id},
                        null);

                if (emailCursor != null) {
                    while (emailCursor.moveToNext()) {
                        email = emailCursor.getString(emailCursor.getColumnIndex(
                                ContactsContract.CommonDataKinds.Email.ADDRESS));
                        break; // 只取第一个邮箱
                    }
                    emailCursor.close();
                }

                // 组装联系人信息
                String contactInfo = "姓名: " + name + "\n电话: " + phoneNumber +
                        "\n邮箱: " + email + "\n----------------";
                contactsList.add(contactInfo);
            }
            cursor.close();
        }

        // 显示联系人信息
        StringBuilder sb = new StringBuilder();
        for (String contact : contactsList) {
            sb.append(contact).append("\n");
        }

        binding.contactsValue.setText(sb.toString());
        Toast.makeText(this, "已获取" + contactsList.size() + "个联系人", Toast.LENGTH_SHORT).show();
    }
}