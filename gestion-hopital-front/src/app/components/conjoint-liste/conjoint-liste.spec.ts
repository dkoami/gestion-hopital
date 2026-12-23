import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ConjointListe } from './conjoint-liste';

describe('ConjointListe', () => {
  let component: ConjointListe;
  let fixture: ComponentFixture<ConjointListe>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConjointListe],
    }).compileComponents();

    fixture = TestBed.createComponent(ConjointListe);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
