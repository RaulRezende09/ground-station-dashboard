import type {
    FootprintResponse,
    GroundTrackResponse,
    PositionResponse,
    PassesResponse,
    Station,
} from '../types.ts'

async function getJson<T>(path: string): Promise<T> {
    const response = await fetch(path)

    if (!response.ok) {
        let message = `Request failed (${response.status})`
        try {
            const body = await response.json()
            if (body.error) message = body.error
        } catch {
            // the response was not JSON; keep the generic message
        }
        throw new Error(message)
    }

    return response.json() as Promise<T>
}

export function fetchPosition(noradId: number) {
    return getJson<PositionResponse>(`/api/satellites/${noradId}/position`)
}

export const TRACK_SPAN_SECONDS = 3600
export const TRACK_STEP_SECONDS = 30

export function fetchGroundTrack(noradId: number) {
    return getJson<GroundTrackResponse>(
        `/api/satellites/${noradId}/groundtrack?spanSeconds=${TRACK_SPAN_SECONDS}&stepSeconds=${TRACK_STEP_SECONDS}`,
    )
}

export function fetchFootprint(noradId: number, minElevationDeg = 10) {
    return getJson<FootprintResponse>(
        `/api/satellites/${noradId}/footprint?minElevationDeg=${minElevationDeg}`,
    )
}

export const PASSES_WINDOW_HOURS = 48

export function fetchPasses(noradId: number, station: Station, minElevationDeg: number) {
    const params = new URLSearchParams({
        lat: String(station.latitudeDeg),
        lon: String(station.longitudeDeg),
        altM: String(station.altitudeM),
        name: station.name,
        minElevationDeg: String(minElevationDeg),
        hours: String(PASSES_WINDOW_HOURS),
    })
    return getJson<PassesResponse>(`/api/satellites/${noradId}/passes?${params}`)
}

export async function fetchSavedStation(): Promise<Station | null> {
    const response = await fetch('/api/station')

    // 204 No Content: nothing has been saved yet.
    if (response.status === 204) return null
    if (!response.ok) throw new Error(`Request failed (${response.status})`)

    return response.json() as Promise<Station>
}

export async function saveStation(station: Station): Promise<Station> {
    const response = await fetch('/api/station', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(station),
    })

    if (!response.ok) {
        let message = `Request failed (${response.status})`
        try {
            const body = await response.json()
            if (body.error) message = body.error
        } catch {
            // the response was not JSON; keep the generic message
        }
        throw new Error(message)
    }

    return response.json() as Promise<Station>
}