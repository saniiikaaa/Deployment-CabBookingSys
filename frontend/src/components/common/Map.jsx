import { MapContainer, TileLayer, Marker, Popup, Polyline } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { MAP_CONFIG } from '../../utils/constants';

// Fix for default marker icons
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-shadow.png',
});

// Custom marker icons
const createIcon = (color) => {
  return L.divIcon({
    className: 'custom-marker',
    html: `<div style="background-color: ${color}; width: 25px; height: 25px; border-radius: 50%; border: 3px solid white; box-shadow: 0 2px 5px rgba(0,0,0,0.3);"></div>`,
    iconSize: [25, 25],
    iconAnchor: [12, 12]
  });
};

const Map = ({ 
  center, 
  zoom = MAP_CONFIG.DEFAULT_ZOOM,
  pickupLocation,
  dropLocation,
  route,
  height = '400px'
}) => {
  const pickupIcon = createIcon(MAP_CONFIG.PICKUP_MARKER_COLOR);
  const dropIcon = createIcon(MAP_CONFIG.DROP_MARKER_COLOR);

  // Determine map center
  let mapCenter = center || MAP_CONFIG.DEFAULT_CENTER;
  if (!center && pickupLocation) {
    mapCenter = pickupLocation;
  }

  return (
    <div style={{ height, width: '100%' }}>
      <MapContainer
        center={mapCenter}
        zoom={zoom}
        style={{ height: '100%', width: '100%', borderRadius: '8px' }}
        key={`${mapCenter[0]}-${mapCenter[1]}`}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        {pickupLocation && (
          <Marker position={pickupLocation} icon={pickupIcon}>
            <Popup>Pickup Location</Popup>
          </Marker>
        )}

        {dropLocation && (
          <Marker position={dropLocation} icon={dropIcon}>
            <Popup>Drop Location</Popup>
          </Marker>
        )}

        {route && route.length > 0 && (
          <Polyline
            positions={route}
            color={MAP_CONFIG.ROUTE_COLOR}
            weight={4}
            opacity={0.7}
          />
        )}
      </MapContainer>
    </div>
  );
};

export default Map;
