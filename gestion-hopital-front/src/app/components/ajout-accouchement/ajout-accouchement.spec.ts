import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AjoutAccouchement } from './ajout-accouchement';

describe('AjoutAccouchement', () => {
  let component: AjoutAccouchement;
  let fixture: ComponentFixture<AjoutAccouchement>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AjoutAccouchement],
    }).compileComponents();

    fixture = TestBed.createComponent(AjoutAccouchement);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
