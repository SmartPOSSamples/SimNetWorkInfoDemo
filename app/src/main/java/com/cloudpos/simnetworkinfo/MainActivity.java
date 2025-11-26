package com.cloudpos.simnetworkinfo;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {


    private static final String TAG = "SIM_NETWORK_INFO";

    private TextView tvInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createView());

        NetworkData data = getSimNetworkInfo(this);

        if (!data.isCellular) {
            tvInfo.setText("Currently, it is not a mobile data network. Please turn off WiFi and turn on mobile data.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Current network: Mobile data (SIM)\n\n");

        sb.append("DNS:\n");
        for (String dns : data.dnsList) {
            sb.append(" - ").append(dns).append("\n");
        }

        sb.append("\nGateway:\n");
        for (String gw : data.gatewayList) {
            sb.append(" - ").append(gw).append("\n");
        }

        tvInfo.setText(sb.toString());

        Log.d(TAG, sb.toString());
    }

    public static class NetworkData {
        public boolean isCellular = false;
        public List<String> dnsList = new ArrayList<>();
        public List<String> gatewayList = new ArrayList<>();
    }


    public static NetworkData getSimNetworkInfo(Context context) {
        NetworkData result = new NetworkData();

        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        Network active = cm.getActiveNetwork();
        if (active == null) {
            return result;
        }

        NetworkCapabilities nc = cm.getNetworkCapabilities(active);
        if (nc == null || !nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            return result;
        }

        result.isCellular = true;

        LinkProperties lp = cm.getLinkProperties(active);
        if (lp == null) {
            return result;
        }

        // ① DNS
        for (InetAddress address : lp.getDnsServers()) {
            result.dnsList.add(address.getHostAddress());
        }

        // ② Gateway
        for (RouteInfo route : lp.getRoutes()) {
            if (route.getGateway() != null && route.hasGateway()) {
                result.gatewayList.add(route.getGateway().getHostAddress());
            }
        }

        return result;
    }

    private TextView createView() {
        tvInfo = new TextView(this);
        tvInfo.setTextSize(20);
        tvInfo.setPadding(40, 80, 40, 40);
        return tvInfo;
    }
}
