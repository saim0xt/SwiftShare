package com.swiftshare.domain

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pDevice
import android.net.wifi.p2p.WifiP2pDeviceList
import android.net.wifi.p2p.WifiP2pInfo
import android.net.wifi.p2p.WifiP2pManager
import android.os.Build
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class DeviceInfo(
    val deviceName: String,
    val deviceAddress: String,
    val status: Int,
    val isGroupOwner: Boolean = false
)

class WifiDirectManager(private val context: Context) {
    
    private val manager: WifiP2pManager? by lazy {
        context.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
    }
    
    private var channel: WifiP2pManager.Channel? = null
    private val peers = mutableListOf<WifiP2pDevice>()
    
    init {
        channel = manager?.initialize(context, context.mainLooper, null)
    }
    
    /**
     * Start discovering peers
     */
    fun discoverPeers(
        onSuccess: () -> Unit,
        onFailure: (Int) -> Unit
    ) {
        if (!checkPermissions()) {
            onFailure(-1)
            return
        }
        
        manager?.discoverPeers(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                onSuccess()
            }
            
            override fun onFailure(reason: Int) {
                onFailure(reason)
            }
        })
    }
    
    /**
     * Stop discovering peers
     */
    fun stopPeerDiscovery() {
        if (checkPermissions()) {
            manager?.stopPeerDiscovery(channel, null)
        }
    }
    
    /**
     * Connect to a device
     */
    fun connectToDevice(
        deviceAddress: String,
        onSuccess: () -> Unit,
        onFailure: (Int) -> Unit
    ) {
        if (!checkPermissions()) {
            onFailure(-1)
            return
        }
        
        val config = WifiP2pConfig().apply {
            deviceAddress = deviceAddress
        }
        
        manager?.connect(channel, config, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                onSuccess()
            }
            
            override fun onFailure(reason: Int) {
                onFailure(reason)
            }
        })
    }
    
    /**
     * Disconnect from current connection
     */
    fun disconnect(onComplete: () -> Unit) {
        if (checkPermissions()) {
            manager?.removeGroup(channel, object : WifiP2pManager.ActionListener {
                override fun onSuccess() {
                    onComplete()
                }
                
                override fun onFailure(reason: Int) {
                    onComplete()
                }
            })
        }
    }
    
    /**
     * Get peer list as Flow
     */
    fun getPeerList(): Flow<List<DeviceInfo>> = callbackFlow {
        if (!checkPermissions()) {
            close()
            return@callbackFlow
        }
        
        val peerListListener = WifiP2pManager.PeerListListener { peerList ->
            peers.clear()
            peers.addAll(peerList.deviceList)
            
            val devices = peerList.deviceList.map { device ->
                DeviceInfo(
                    deviceName = device.deviceName,
                    deviceAddress = device.deviceAddress,
                    status = device.status
                )
            }
            trySend(devices)
        }
        
        manager?.requestPeers(channel, peerListListener)
        
        awaitClose()
    }
    
    /**
     * Request connection info
     */
    fun requestConnectionInfo(onInfoAvailable: (WifiP2pInfo) -> Unit) {
        if (!checkPermissions()) {
            return
        }
        
        manager?.requestConnectionInfo(channel) { info ->
            onInfoAvailable(info)
        }
    }
    
    /**
     * Create group (become group owner)
     */
    fun createGroup(
        onSuccess: () -> Unit,
        onFailure: (Int) -> Unit
    ) {
        if (!checkPermissions()) {
            onFailure(-1)
            return
        }
        
        manager?.createGroup(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() {
                onSuccess()
            }
            
            override fun onFailure(reason: Int) {
                onFailure(reason)
            }
        })
    }
    
    /**
     * Check if required permissions are granted
     */
    private fun checkPermissions(): Boolean {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.NEARBY_WIFI_DEVICES,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        
        return permissions.all {
            ActivityCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        stopPeerDiscovery()
        channel = null
    }
}
