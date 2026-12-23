import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ListeAccouchement } from './liste-accouchement';

describe('ListeAccouchement', () => {
  let component: ListeAccouchement;
  let fixture: ComponentFixture<ListeAccouchement>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ListeAccouchement],
    }).compileComponents();

    fixture = TestBed.createComponent(ListeAccouchement);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
