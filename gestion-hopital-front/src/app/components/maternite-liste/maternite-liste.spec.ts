import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MaterniteListe } from './maternite-liste';

describe('MaterniteListe', () => {
  let component: MaterniteListe;
  let fixture: ComponentFixture<MaterniteListe>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MaterniteListe],
    }).compileComponents();

    fixture = TestBed.createComponent(MaterniteListe);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
