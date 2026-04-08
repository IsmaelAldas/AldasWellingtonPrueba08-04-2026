package uta.edu.ec.addressbookapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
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
import com.google.android.material.textfield.TextInputLayout;
import uta.edu.ec.addressbookapp.data.DatabaseDescription.Contact;

public class AddEditFragment extends Fragment implements LoaderManager.LoaderCallbacks<Cursor> {

    public interface AddEditFragmentListener {
        void onAddEditCompleted(Uri contactUri);
    }

    private static final int CONTACT_LOADER = 0;
    private AddEditFragmentListener listener;
    private Uri contactUri;
    private boolean addingNewContact = true;

    private TextInputLayout nameLayout;
    private TextInputLayout phoneLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout zipLayout;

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

        nameLayout = view.findViewById(R.id.nameLayout);
        phoneLayout = view.findViewById(R.id.phoneLayout);
        emailLayout = view.findViewById(R.id.emailLayout);
        zipLayout = view.findViewById(R.id.zipLayout);

        nameEditText = view.findViewById(R.id.nameTextInputEditText);
        phoneEditText = view.findViewById(R.id.phoneTextInputEditText);
        emailEditText = view.findViewById(R.id.emailTextInputEditText);
        streetEditText = view.findViewById(R.id.streetTextInputEditText);
        cityEditText = view.findViewById(R.id.cityTextInputEditText);
        stateEditText = view.findViewById(R.id.stateTextInputEditText);
        zipEditText = view.findViewById(R.id.zipTextInputEditText);
        saveButton = view.findViewById(R.id.saveContactButton);

        saveButton.setOnClickListener(v -> {
            if (validateForm()) {
                saveContact();
            }
        });

        nameEditText.addTextChangedListener(formTextWatcher);
        phoneEditText.addTextChangedListener(formTextWatcher);
        emailEditText.addTextChangedListener(formTextWatcher);
        zipEditText.addTextChangedListener(formTextWatcher);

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

    private final TextWatcher formTextWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            String name = nameEditText.getText().toString().trim();
            saveButton.setEnabled(!name.isEmpty());
            
            // Clear errors when typing
            nameLayout.setError(null);
            phoneLayout.setError(null);
            emailLayout.setError(null);
            zipLayout.setError(null);
        }

        @Override
        public void afterTextChanged(Editable s) {}
    };

    private boolean validateForm() {
        boolean isValid = true;

        // Nombre obligatorio: No vacío ni solo espacios
        String name = nameEditText.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            nameLayout.setError(getString(R.string.error_name_required));
            isValid = false;
        }

        // Email opcional con validación
        String email = emailEditText.getText().toString().trim();
        if (!TextUtils.isEmpty(email) && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_email_invalid));
            isValid = false;
        }

        // Teléfono de 10 dígitos (Solo números ya garantizado por inputType="phone" en XML)
        String phone = phoneEditText.getText().toString().trim().replace(" ", "")
                .replace("-", "");
        if (phone.length() != 10) {
            phoneLayout.setError(getString(R.string.error_phone_invalid));
            isValid = false;
        }

        // ZIP de 5 dígitos (Solo números ya garantizado por inputType="number" en XML)
        String zip = zipEditText.getText().toString().trim();
        if (zip.length() != 5) {
            zipLayout.setError(getString(R.string.error_zip_invalid));
            isValid = false;
        }

        return isValid;
    }

    private void saveContact() {
        ContentValues values = new ContentValues();
        values.put(Contact.COLUMN_NAME, nameEditText.getText().toString().trim());
        values.put(Contact.COLUMN_PHONE, phoneEditText.getText().toString().trim()
                .replace(" ", "").replace("-",""));
        values.put(Contact.COLUMN_EMAIL, emailEditText.getText().toString().trim());
        values.put(Contact.COLUMN_STREET, streetEditText.getText().toString().trim());
        values.put(Contact.COLUMN_CITY, cityEditText.getText().toString().trim());
        values.put(Contact.COLUMN_STATE, stateEditText.getText().toString().trim());
        values.put(Contact.COLUMN_ZIP, zipEditText.getText().toString().trim());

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
