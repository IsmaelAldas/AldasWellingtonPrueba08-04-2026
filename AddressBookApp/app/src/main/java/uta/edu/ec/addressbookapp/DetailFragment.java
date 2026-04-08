package uta.edu.ec.addressbookapp;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;
import uta.edu.ec.addressbookapp.data.DatabaseDescription.Contact;

public class DetailFragment extends Fragment implements LoaderManager.LoaderCallbacks<Cursor> {

    public interface DetailFragmentListener {
        void onEditContact(Uri contactUri);
        void onContactDeleted(ContentValues deletedContact);
    }

    private static final int CONTACT_LOADER = 0;
    private DetailFragmentListener listener;
    private Uri contactUri;

    private TextView nameTextView;
    private TextView phoneTextView;
    private TextView emailTextView;
    private TextView streetTextView;
    private TextView cityTextView;
    private TextView stateTextView;
    private TextView zipTextView;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        listener = (DetailFragmentListener) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_details, container, false);
        setHasOptionsMenu(true);

        Bundle arguments = getArguments();
        if (arguments != null) {
            contactUri = arguments.getParcelable(MainActivity.CONTACT_URI);
        }

        nameTextView = view.findViewById(R.id.nameTextView);
        phoneTextView = view.findViewById(R.id.phoneTextView);
        emailTextView = view.findViewById(R.id.emailTextView);
        streetTextView = view.findViewById(R.id.streetTextView);
        cityTextView = view.findViewById(R.id.cityTextView);
        stateTextView = view.findViewById(R.id.stateTextView);
        zipTextView = view.findViewById(R.id.zipTextView);

        LoaderManager.getInstance(this).initLoader(CONTACT_LOADER, null, this);

        return view;
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.fragment_details_menu, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            listener.onEditContact(contactUri);
            return true;
        } else if (id == R.id.action_delete) {
            deleteContact();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void deleteContact() {
        if (getFragmentManager().findFragmentByTag("confirm deletion") == null) {
            ConfirmDeleteDialogFragment confirmDelete = new ConfirmDeleteDialogFragment();
            confirmDelete.setTargetFragment(this, 0);
            confirmDelete.show(getFragmentManager(), "confirm deletion");
        }
    }

    private ContentValues getContactValues() {
        ContentValues values = new ContentValues();
        values.put(Contact.COLUMN_NAME, nameTextView.getText().toString());
        values.put(Contact.COLUMN_PHONE, phoneTextView.getText().toString());
        values.put(Contact.COLUMN_EMAIL, emailTextView.getText().toString());
        values.put(Contact.COLUMN_STREET, streetTextView.getText().toString());
        values.put(Contact.COLUMN_CITY, cityTextView.getText().toString());
        values.put(Contact.COLUMN_STATE, stateTextView.getText().toString());
        values.put(Contact.COLUMN_ZIP, zipTextView.getText().toString());
        return values;
    }

    public static class ConfirmDeleteDialogFragment extends DialogFragment {
        @NonNull
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle(R.string.confirm_delete);
            builder.setMessage(R.string.confirm_delete);
            builder.setPositiveButton(R.string.delete, (dialog, which) -> {
                DetailFragment detailFragment = (DetailFragment) getTargetFragment();
                ContentValues deletedValues = detailFragment.getContactValues();
                detailFragment.getActivity().getContentResolver().delete(detailFragment.contactUri, null, null);
                detailFragment.listener.onContactDeleted(deletedValues);
            });
            builder.setNegativeButton(R.string.cancel, null);
            return builder.create();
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
            nameTextView.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_NAME)));
            phoneTextView.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_PHONE)));
            emailTextView.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_EMAIL)));
            streetTextView.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_STREET)));
            cityTextView.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_CITY)));
            stateTextView.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_STATE)));
            zipTextView.setText(data.getString(data.getColumnIndexOrThrow(Contact.COLUMN_ZIP)));
        }
    }

    @Override
    public void onLoaderReset(@NonNull Loader<Cursor> loader) {}
}
