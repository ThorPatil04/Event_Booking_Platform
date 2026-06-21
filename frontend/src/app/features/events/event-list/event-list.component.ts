import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';

interface EventSummary {
  id: string;
  title: string;
  category: string;
  location: string;
  startTime: string;
  totalSeats: number;
}

@Component({
  selector: 'app-event-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './event-list.component.html'
})
export class EventListComponent implements OnInit {
  events: EventSummary[] = [];

  constructor(private http: HttpClient) {}

  ngOnInit() {
    this.http.get<EventSummary[]>('/api/events').subscribe(events => this.events = events);
  }
}
