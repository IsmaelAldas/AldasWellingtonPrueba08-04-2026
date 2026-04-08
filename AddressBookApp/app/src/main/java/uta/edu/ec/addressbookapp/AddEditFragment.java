package uta.edu.ec.addressbookapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;
import com.google.android.material.textfield.TextInputEditText;
import uta.edu.ec.addressbookapp.data.DatabaseDescription.Contact;

public class AddEditFragment extends Fragment implements LoaderManager.LoaderCallbacks<Cursor> {

    public interface AddEditFragmentListener {
        void onAddEditCompleted(Uri contactUri);
    }

    private static final int CONTACT_LOADER = 0;
    private AddEditFragmentListener listener;
    private Uri contactUri;
    private boolean addingNewContact = true;

    private TextInputEditText nameEditText;
    private TextInputEditText phoneEditText;
    private TextInputEditText emailEditText;
    private TextInputEditText streetEditText;
    private TextInputEditText cityEditText;
    private TextInputEditText stateEditText;
    private TextInputEditText zipEditText;
    private Button saveButton;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        listener = (AddEditFragmentListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_edit, container, false);

        nameEditText = view.findViewById(R.id.nameTextInputLayout);
        phoneEditText = view.findViewById(R.id.phoneTextInputLayout);
        emailEditText = view.findViewById(R.id.emailTextInputLayout);
        streetEditText = view.findViewById(R.id.streetTextInputLayout);
        cityEditText = view.findViewById(R.id.cityTextInputLayout);
        stateEditText = view.findViewById(R.id.stateTextInputLayout);
        zipEditText = view.findViewById(R.id.zipTextInputLayout);
        saveButton = view.findViewById(R.id.saveContactButton);

        saveButton.setOnClickListener(v -> saveContact());

        nameEditText.addTextChangedListener(nameChangedWatcher);

        Bundle arguments = getArguments();
        if (arguments != null) {
            addingNewContact = false;
            contactUri = arguments.getParcelable(MainActivity.CONTACT_URI);
        }

        if (contactUri != null) {
            LoaderManager.getInstance(this).initLoader(CONTACT_LOADER, null, this);
        }

        return view;
    }

    private final TextWatcher nameChangedWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            saveButton.setEnabled(s.toString().trim().length() > 0);
        }

        @Override
        public void afterTextChanged(Editable s) {}
    };

    private void saveContact() {
        ContentValues values = new ContentValues();
        values.put(Contact.COLUMN_NAME, nameEditText.getText().toString());
        values.put(Contact.COLUMN_PHONE, phoneEditText.getText().toString());
        values.put(Contact.COLUMN_EMAIL, emailEditText.getText().toString());
        values.put(Contact.COLUMN_STREET, streetEditText.getText().toString());
        values.put(Contact.COLUMN_CITY, cityEditText.getText().toString());
        values.put(Contact.COLUMN_STATE, stateEditText.getText().toString());
        values.put(Contact.COLUMN_ZIP, zipEditText.getText().toString());

        if (addingNewContact) {
            Uri newContactUri = getActivity().getContentResolver().insert(Contact.CONTENT_URI, values);
            if (newContactUri != null) {
                listener.onAddEditCompleted(newContactUri);
            }
        } else {
            getActivity().getContentResolver().update(contactUri, values, null, null);
            listener.onAddEditCompleted(contactUri);
        }
    }

    @NonNull
    @Override
    public Loader<Cursor> onCreateLoader(int id, @Nullable Bundle args) {
        return new CursorLoader(getActivity(), contactUri, null, null, null, null);
    }

    @Override
    public void onLoadFinished(@NonNull Loader<Cursor> loader, Cursor data) {
        if (data != null && data.moveToFirst()) {
            nameEditText.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_NAME)));
            phoneEditText.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_PHONE)));
            emailEditText.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_EMAIL)));
            streetEditText.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_STREET)));
            cityEditText.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_CITY)));
            stateEditText.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_STATE)));
            zipEditText.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_ZIP)));
        }
    }

    @Override
    public void onLoaderReset(@NonNull Loader<Cursor> loader) {}
}
