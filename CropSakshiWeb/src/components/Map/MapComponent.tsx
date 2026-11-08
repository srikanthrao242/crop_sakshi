import React, { RefObject, useEffect, useRef, useState } from "react";
import { MapContainer, TileLayer, FeatureGroup, Marker } from "react-leaflet";
import "leaflet/dist/leaflet.css";
import { LatLng, LatLngExpression, Map } from "leaflet";
import L from "leaflet";
import { EditControl } from "react-leaflet-draw";
import { IGeoFenceLayers } from "../../context/MapContext";
import { MapGeoFenceActions } from "../../api/actions/MapGeoFenceActions";
import { CiLocationOn } from "react-icons/ci";
import { renderToStaticMarkup } from "react-dom/server";


export interface IMapMapFeatureGroupProp {
    featureGroupRef: React.MutableRefObject<L.FeatureGroup<any>>
    mapLayers: IGeoFenceLayers[],
    setMapLayers: (layers: IGeoFenceLayers[]) => void
    setCenter: (cen: LatLngExpression) => void
}

function postgisGeo(s: LatLng[] | LatLng[][] | LatLng[][][], isPolygon: boolean): string {
    if (s.length > 0 && !Array.isArray(s[0]) && s[0] instanceof LatLng) {
        if (isPolygon) {
            var res = s as LatLng[]
            res.push(res[0])
            return "(" + res.map(a => {
                return [a.lat, a.lng].join(" ")
            }).join(", ") + ")"
        }
        return "(" + s.map(v => {
            const a = v as LatLng
            return [a.lat, a.lng].join(" ")
        }).join(", ") + ")"
    } else {
        return "(" + s.map(v => postgisGeo(v as LatLng[] | LatLng[][] | LatLng[][][], isPolygon)).join(", ") + ")"
    }
}

export function MapFeatureGroup(props: IMapMapFeatureGroupProp) {

    const [currentLocation, setCurrentLocation] = useState<LatLng>();

    const iconMarkup = renderToStaticMarkup(
        <CiLocationOn style={{ color: "blue", height: "150%", width: "150%" }} />
    );

    const iconCurrentLocation = L.divIcon({
        className: 'custom icon',
        html: iconMarkup
    });

    useEffect(() => {
        if (navigator.geolocation) {
            navigator.geolocation.getCurrentPosition(
                (position) => {
                    const { latitude, longitude } = position.coords;
                    props.setCenter({ lat: latitude, lng: longitude } as LatLng)
                    setCurrentLocation({ lat: latitude, lng: longitude } as LatLng);
                },
                (error) => {
                    console.error('Error getting current location:', error);
                }
            );
        } else {
            console.error('Geolocation is not supported by this browser.');
        }
    }, []);

    const _onCreate = (e: any) => {
        const { layerType, layer, } = e;
        const { _leaflet_id } = layer;
        var layers = [] as IGeoFenceLayers[]
        if (layerType === "polygon") {
            layers = [
                ...props.mapLayers,
                { active: true, geo: { type: "Polygon", coordinates: layer.getLatLngs()[0] } },
            ]
            props.setMapLayers(layers);

        } else if (layerType === "polyline") {
            layers = [
                ...props.mapLayers,
                { active: true, geo: { type: "LineString", coordinates: layer.getLatLngs() } },
            ]
            props.setMapLayers(layers);

        }

        layers.forEach(element => {
            MapGeoFenceActions.CreateEntity(element)
        });
    };

    const _onEdited = (e: any) => {
        const {
            layers: { _layers },
        } = e;
        Object.values(_layers).map((v: any) => {
            const lay = props.mapLayers.map((l) =>
                l.id === v._leaflet_id
                    ? { ...l, latlngs: { ...v.editing.latlngs[0] } }
                    : l
            )

            props.setMapLayers(lay);

            lay.forEach(ele => {
                MapGeoFenceActions.UpdateEntity(ele)
            })
        });
    };

    const _onDeleted = (e: any) => {
        const {
            layers: { _layers }
        } = e;

        Object.values(_layers).map((v: any) => {
            var lay = props.mapLayers.filter((l) => l.id === v._leaflet_id)
            lay.forEach(ele => {
                MapGeoFenceActions.UpdateEntity({ ...ele, active: false })
            })
        });
    };

    return <FeatureGroup ref={props.featureGroupRef}>
        <EditControl
            position="topright"
            onCreated={_onCreate}
            onEdited={_onEdited}
            onDeleted={_onDeleted}
            draw={{
                rectangle: false,
                circle: false,
                circlemarker: false,
                marker: false,
            }}
        />
        {currentLocation && <Marker icon={iconCurrentLocation} position={currentLocation} />}
    </FeatureGroup>
}

export default function MapComponent(props: React.PropsWithChildren) {

    const mapRef: RefObject<Map> | undefined = useRef(null);

    const [center, setCenter] = useState<LatLngExpression>([17.509489, 78.304077])

    const [mapLayers, setMapLayers] = useState([] as IGeoFenceLayers[]);

    const featureGroupRef = useRef(L.featureGroup());

    const [showDrawingTool, setShowDrawingTool] = useState(true);


    useEffect(() => {
        MapGeoFenceActions.GetEntityListJson({ active: true }).then(res => {
            if (res.payload && res.payload.length > 0) {
                setMapLayers(res.payload)
            }
        })
    }, [])

    useEffect(() => {
        mapLayers.forEach(ml => {
            featureGroupRef.current.addLayer(new L.Polygon(ml.geo.coordinates));
        })
    }, [featureGroupRef.current, mapLayers])



    useEffect(() => {
        const timer = setTimeout(() => {
            window.dispatchEvent(new Event('resize'));
        }, 250)
        return () => clearTimeout(timer)

    }, []);

    return (
        <MapContainer center={center}
            className={"fr8-tile-body-content"}
            zoom={14}
            scrollWheelZoom={false}
            ref={mapRef}
            style={{ height: "100%", width: "100%", position: "relative" }}>
            {showDrawingTool && <MapFeatureGroup setCenter={setCenter} featureGroupRef={featureGroupRef} mapLayers={mapLayers} setMapLayers={setMapLayers} />}
            <TileLayer
                attribution="Tiles &copy; Carto"
                url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
        </MapContainer>
    );
}

