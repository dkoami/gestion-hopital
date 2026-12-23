import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AjoutConjoint } from './ajout-conjoint';

describe('AjoutConjoint', () => {
  let component: AjoutConjoint;
  let fixture: ComponentFixture<AjoutConjoint>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AjoutConjoint],
    }).compileComponents();

    fixture = TestBed.createComponent(AjoutConjoint);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
