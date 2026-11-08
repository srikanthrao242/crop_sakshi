import React, { PropsWithChildren, useContext, useState } from 'react'
import { CalendarEvent } from '../components/Dashboard/MeetingCalendar'
import { IProposal } from '../api/actions/ProposalsActions'



interface ISchedulersContext {
    scheduler: CalendarEvent[] | [],
    setSchedulers: (societies: CalendarEvent[] | []) => void,
    proposals: IProposal[] | [],
    setProposals: (societies: IProposal[] | []) => void,
    editSchedulerContext: CalendarEvent | undefined,
    setEditSchedulerContext: (user: CalendarEvent | undefined) => void,
}

const defaultContext = {
    scheduler: [] as CalendarEvent[],
    setSchedulers: (scheduler: CalendarEvent[] | []) => null,
    proposals: [] as IProposal[],
    setProposals: (scheduler: IProposal[] | []) => null,
    editSchedulerContext: undefined,
    setEditSchedulerContext: (scheduler: CalendarEvent | undefined) => null,
}


const SchedulerContext = React.createContext<ISchedulersContext>(defaultContext)

export function useScheduler() {
    return useContext(SchedulerContext)
}

export function SchedulerProvider(props: PropsWithChildren) {
    const [editSchedulerContext, setEditSchedulerContext] = useState<CalendarEvent>()
    const [scheduler, setSchedulers] = useState<CalendarEvent[] | []>([])
    const [proposals, setProposals] = useState<IProposal[] | []>([])

    const value = {
        scheduler,
        setSchedulers,
        proposals,
        setProposals,
        editSchedulerContext,
        setEditSchedulerContext,
    }

    return (
        <SchedulerContext.Provider value={value}>
            {props.children}
        </SchedulerContext.Provider>
    )

}
