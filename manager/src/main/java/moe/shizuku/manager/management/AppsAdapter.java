package moe.shizuku.manager.management;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import rikka.recyclerview.BaseRecyclerViewAdapter;
import rikka.recyclerview.ClassCreatorPool;
import moe.shizuku.manager.authorization.AuthorizationManager;

public class AppsAdapter extends BaseRecyclerViewAdapter<ClassCreatorPool> {

    public static final class HeaderMarker {}

    public AppsAdapter() {
        super();

        getCreatorPool().putRule(HeaderMarker.class, ToggleAllViewHolder.CREATOR);
        getCreatorPool().putRule(PackageInfo.class, AppViewHolder.CREATOR);
        getCreatorPool().putRule(Object.class, EmptyViewHolder.CREATOR);
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        return getItemAt(position).hashCode();
    }

    @Override
    public ClassCreatorPool onCreateCreatorPool() {
        return new ClassCreatorPool();
    }

    private final List<PackageInfo> allApps = new ArrayList<>();
    private String query = "";
    private PackageManager packageManager;

    public void updateData(List<PackageInfo> data) {
        allApps.clear();
        allApps.addAll(data);
        applyFilter();
    }

    public void filter(String text, PackageManager pm) {
        query = text.trim().toLowerCase(Locale.ROOT);
        packageManager = pm;
        applyFilter();
    }

    private void applyFilter() {
        List<PackageInfo> shown = new ArrayList<>();
        for (PackageInfo pi : allApps) {
            if (query.isEmpty() || matches(pi)) shown.add(pi);
        }
        getItems().clear();
        if (shown.isEmpty()) {
            getItems().add(new Object());
        } else {
            getItems().add(new HeaderMarker());
            getItems().addAll(shown);
        }
        notifyDataSetChanged();
    }

    private boolean matches(PackageInfo pi) {
        if (pi.packageName.toLowerCase(Locale.ROOT).contains(query)) return true;
        String label = pi.applicationInfo.loadLabel(packageManager).toString();
        return label.toLowerCase(Locale.ROOT).contains(query);
    }
}
