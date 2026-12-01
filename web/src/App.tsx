import { useEffect, useRef, useState } from 'react'
import { PassList } from './components/PassList'
import { PolarPlot } from './components/PolarPlot'
import { SatelliteMap } from './components/SatelliteMap'
import { SatelliteSelector } from './components/SatelliteSelector'
import { StationForm } from './components/StationForm'
import { DEFAULT_MIN_ELEVATION_DEG, DEFAULT_STATION } from './data/stations.ts'
import { SATELLITES } from './data/satellites.ts'
import { usePasses } from './hooks/usePasses.ts'
import { fetchSavedStation, saveStation } from './services/api.ts'
import type { Station } from './types.ts'

function App() {
    const [noradId, setNoradId] = useState(SATELLITES[0].noradId)
    const [station, setStation] = useState<Station>(DEFAULT_STATION)
    const [minElevationDeg, setMinElevationDeg] = useState(DEFAULT_MIN_ELEVATION_DEG)
    const [selectedAos, setSelectedAos] = useState<string | null>(null)

    const [saveMessage, setSaveMessage] = useState<string | null>(null)
    // Becomes true as soon as the user applies the form, so a slow
    // "load saved station" response never overwrites what they typed.
    const userEditedRef = useRef(false)

    useEffect(() => {
        let cancelled = false
        fetchSavedStation()
            .then((saved) => {
                if (!cancelled && saved && !userEditedRef.current) setStation(saved)
            })
            .catch(() => {
                // No saved station (or the server is waking up): keep the default one.
            })
        return () => {
            cancelled = true
        }
    }, [])

    const { data, loading, error } = usePasses(noradId, station, minElevationDeg)

    // The clicked pass if it is still in the list; otherwise the first pass.
    const passes = data?.passes ?? null
    const selectedPass =
        passes?.find((pass) => pass.aos === selectedAos) ?? passes?.[0] ?? null

    function handleApply(newStation: Station, newMinElevation: number) {
        userEditedRef.current = true
        setStation(newStation)
        setMinElevationDeg(newMinElevation)

        setSaveMessage('Saving station...')
        saveStation(newStation)
            .then(() => setSaveMessage('Station saved'))
            .catch((e: Error) => setSaveMessage(`Could not save the station: ${e.message}`))
    }

    return (
        <div className="relative h-screen w-screen">
            <SatelliteMap noradId={noradId} station={station} />
            <SatelliteSelector selected={noradId} onSelect={setNoradId} />

            <aside className="absolute bottom-4 left-4 flex max-h-[70vh] w-80 max-w-[calc(100vw-2rem)] flex-col gap-3 overflow-y-auto rounded bg-white/95 p-3 shadow">
                <h2 className="text-sm font-semibold text-slate-800">Ground station</h2>
                <StationForm
                    key={`${station.name}|${station.latitudeDeg}|${station.longitudeDeg}|${station.altitudeM}`}
                    station={station}
                    minElevationDeg={minElevationDeg}
                    onApply={handleApply}
                />
                <p className="text-xs text-slate-500">
                    {saveMessage ?? 'The saved station is shared and public: never use a home address.'}
                </p>
                <h2 className="text-sm font-semibold text-slate-800">Next passes</h2>
                <PassList
                    passes={passes}
                    loading={loading}
                    error={error}
                    selectedAos={selectedPass?.aos ?? null}
                    onSelect={setSelectedAos}
                />
            </aside>

            <section className="absolute bottom-8 right-4 w-72 max-w-[calc(100vw-2rem)] rounded bg-white/95 p-3 shadow">
                <h2 className="mb-2 text-sm font-semibold text-slate-800">Sky view</h2>
                <PolarPlot pass={selectedPass} />
            </section>
        </div>
    )
}

export default App